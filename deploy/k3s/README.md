# Deploying WoBBot to k3s (x86_64)

These manifests deploy WoBBot onto a **k3s** server (`linux/amd64`) using a container image published to GitHub Container Registry (`ghcr.io/17thshard/wobbot`).

## Architecture Overview

- **Outbound-only workload:** WoBBot connects to the Discord Gateway over WebSockets (`wss://`) and queries the Palanaeum REST API (`ARCANUM_URL/api/...`) over HTTPS. It does not listen on any inbound port, so no `Service`, `Ingress`, or open inbound firewall ports are needed.
- **Stateless:** Active search panels live in memory only, so no `PersistentVolumeClaim` is needed.
- **Single replica with `Recreate` strategy:** Running two instances with the same `DISCORD_TOKEN` causes duplicate gateway sessions and interaction handling, so `deployment.yaml` enforces `replicas: 1` and `strategy.type: Recreate`.
- **Non-root, read-only container:** Matches the `wobbot` user (`10001:10001`) from the root `Dockerfile`, runs with `readOnlyRootFilesystem: true`, and mounts an `emptyDir` at `/tmp` for JVM temporary files.

---

## 1. Build and Push the Image to GHCR

GitHub Container Registry (`ghcr.io`) pairs directly with `17thshard/WoBBot`. The runtime stage in the root `Dockerfile` sets `org.opencontainers.image.source` so pushed images link automatically to the repository.

1. Authenticate Docker with a GitHub **Personal Access Token (classic)** (`ghp_...`) that has the `write:packages` scope (which also grants `read:packages`; fine-grained `github_pat_...` tokens are not supported by GHCR):
   ```bash
   echo "$GITHUB_TOKEN" | docker login ghcr.io -u <your-github-username> --password-stdin
   ```

2. Build and push the `linux/amd64` image:
   ```bash
   SHA=$(git rev-parse --short HEAD)
   docker build --platform linux/amd64 \
     -t ghcr.io/17thshard/wobbot:latest \
     -t "ghcr.io/17thshard/wobbot:$SHA" \
     .
   docker push ghcr.io/17thshard/wobbot:latest
   docker push "ghcr.io/17thshard/wobbot:$SHA"
   ```

3. On your first push, open the package page on GitHub (`https://github.com/orgs/17thshard/packages` -> `wobbot` -> **Package settings**) and either:
   - set visibility to **Public** so k3s can pull without credentials, **or**
   - keep it private, create a `docker-registry` pull secret in the `wobbot` namespace, and uncomment `imagePullSecrets` in `deploy/k3s/deployment.yaml`:
     ```bash
     kubectl -n wobbot create secret docker-registry ghcr-pull-secret \
       --docker-server=ghcr.io \
       --docker-username=<your-github-username> \
       --docker-password="$GITHUB_TOKEN"
     ```

---

## 2. Prepare the k3s Server

If k3s is not already installed on your server:

1. Install k3s:
   ```bash
   curl -sfL https://get.k3s.io | sh -
   ```
   *(If you already have a k3s cluster running — for example hosting Palanaeum — WoBBot deploys cleanly alongside it in its own `wobbot` namespace.)*

2. Ensure outbound TCP `443` (HTTPS/WSS) is allowed to `discord.com`, Discord's Gateway hosts, and your configured `ARCANUM_URL` (default `https://wob.coppermind.net`). No inbound ports are required for WoBBot.

3. **Ubuntu 25.10 / 26.04 AppArmor stacking note:** If pods hang with empty logs on newer Ubuntu kernels (`sudo dmesg | grep -i apparmor` showing `converted to stacking`) with older k3s/containerd builds, set `kernel.apparmor_restrict_unprivileged_unconfined = 0` in `/etc/sysctl.d/99-apparmor-k3s.conf`, run `sudo sysctl --system`, and restart k3s (`sudo systemctl restart k3s`).

---

## 3. Configure & Apply Manifests

1. Review `deploy/k3s/configmap.yaml`:
   - Keep `ARCANUM_URL` set to the **public** Palanaeum URL (default `https://wob.coppermind.net`) even if Palanaeum runs on the same k3s cluster — WoBBot uses `ARCANUM_URL` to build user-facing clickable links in Discord embeds.
   - Leave `TEST_GUILD` commented out for production global commands. For fast testing in a single server, uncomment `TEST_GUILD` and set it to your test server's Snowflake ID. **Do not set `TEST_GUILD: ""`** (an empty string causes a startup crash).

2. Create your gitignored Secret from the template and add your Discord bot token:
   ```bash
   cp deploy/k3s/secret.example.yaml deploy/k3s/secret.yaml
   ```
   Edit `deploy/k3s/secret.yaml`:
   - Set `DISCORD_TOKEN` to your bot token from the [Discord Developer Portal](https://discord.com/developers/applications).
   - *(Optional)* Uncomment and set `ARCANUM_TOKEN` for unlimited API calls to Palanaeum. If running Palanaeum on the same cluster, you can generate a token with:
     ```bash
     kubectl -n palanaeum exec deploy/web -c web -- python3 manage.py drf_create_token <username>
     ```
     **Do not set `ARCANUM_TOKEN: ""`** — leave the key commented out if unused, otherwise WoBBot sends an empty `Authorization: Token ` header and Palanaeum rejects requests with HTTP `401`.

3. Apply the namespace, secret, and Kustomize bundle:
   ```bash
   kubectl apply -f deploy/k3s/namespace.yaml
   kubectl apply -f deploy/k3s/secret.yaml
   kubectl apply -k deploy/k3s
   ```

4. Make sure the bot has been invited to your Discord server(s) with both the `bot` and `applications.commands` OAuth2 scopes so slash commands (`/wob`, `/wobs`, `/wobrandom`, and `/wobabout`) appear.

---

## 4. Verify & Operate

- **Watch pod startup and stream logs:**
  ```bash
  kubectl -n wobbot get pods -w
  kubectl -n wobbot logs -f deploy/wobbot
  ```
  A healthy startup logs `Registering commands globally` (or `Registering commands on test guild`) followed by `Logging in`.

- **Deploy a newly pushed `:latest` image:**
  ```bash
  kubectl -n wobbot rollout restart deployment/wobbot
  kubectl -n wobbot rollout status deployment/wobbot
  ```

- **Pin a specific commit tag instead of `:latest`:**
  ```bash
  kubectl -n wobbot set image deployment/wobbot wobbot="ghcr.io/17thshard/wobbot:<sha>"
  ```

- **Update configuration or secrets:**
  ```bash
  # After editing deploy/k3s/configmap.yaml or deploy/k3s/secret.yaml:
  kubectl apply -f deploy/k3s/secret.yaml
  kubectl apply -k deploy/k3s
  kubectl -n wobbot rollout restart deployment/wobbot
  ```
  *(Kubernetes does not automatically restart pods when a referenced ConfigMap or Secret changes, so trigger a rollout restart afterwards.)*

- **Check memory usage / tune JVM heap:**
  `deployment.yaml` sets `JAVA_OPTS="-XX:MaxRAMPercentage=70.0"` with a `512Mi` memory limit (`192Mi` request). Inspect live usage with:
  ```bash
  kubectl -n wobbot top pod
  ```
