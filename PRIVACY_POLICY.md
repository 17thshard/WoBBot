# Privacy Policy

**Last Updated:** December 1, 2026

This Privacy Policy explains how the official hosted instance of **WoBBot** ("the Bot"), operated by **17th Shard** ("we", "us", or "our"), handles data when you add or interact with the Bot on Discord.

By inviting WoBBot to a Discord server or using its commands and interactive components, you acknowledge the practices described in this Privacy Policy and agree to our [Terms of Service](TERMS_OF_SERVICE.md).

---

## 1. Summary: Stateless Architecture (No Persistent Storage)

WoBBot is a stateless interface that fetches publicly available entries from **Arcanum** ([wob.coppermind.net](https://wob.coppermind.net)) and displays them in Discord.

- **We do not store any user, server, channel, or message data.** WoBBot has no database, no persistent disk storage, and no user analytics or tracking.
- **We do not read regular server messages.** WoBBot uses Discord slash commands and message buttons only; it does not request or use privileged Discord Gateway intents (`Message Content`, `Server Members`, or `Presence`).

## 2. Data Processed Transiently

To respond to commands and button clicks you initiate, WoBBot transiently processes a minimal amount of data provided by the Discord API:

- **Command Inputs:** The Arcanum entry ID/URL (e.g., `/wob`) or search query (e.g., `/wobs`) that you explicitly submit in a slash command.
- **Interaction and Permission Metadata:** Standard Discord interaction payloads (such as the interaction ID/token, the invoking user's Discord User ID, and, when checking button permissions in a server, whether the clicking user has Discord's `Manage Messages` permission).
- **Temporary In-Memory Search State:** When you run a search command (`/wobs`), WoBBot temporarily holds your search query, fetched Arcanum result pages, and your Discord User ID in volatile memory (RAM) solely so pagination (`⏮`, `◀`, `▶`, `⏭`), confirm (`✓`), and delete (`✖`) buttons function and remain restricted to the requester or server moderators with `Manage Messages`. This state is never written to disk and is removed from memory when you confirm or delete the search panel, or when the Bot restarts.
- **Discord Button Component Metadata:** Delete buttons attached to Bot responses embed the invoking user's Discord User ID in Discord's button `custom_id` field (stored on Discord's servers as part of the Discord message, not stored by WoBBot) so WoBBot can verify who is authorized to delete that response later.
- **Error Handling and Runtime Logs:** If an unexpected error occurs while handling a command, WoBBot sends an ephemeral error message (visible only to you) in Discord rather than storing error reports in a database. Operational container output on our hosting infrastructure records basic process lifecycle messages (such as startup and command registration) and is not used to log user IDs or command histories.

### Data We Do Not Collect

WoBBot does **not** collect, log, or store:

- Message histories or general chat messages in servers or direct messages.
- Server member lists, presence/online status, voice data, or user profiles.
- Email addresses, IP addresses from Discord users, payment information, or personal account credentials.

## 3. How Data Is Used and Discord Developer Policy Commitments

Transient interaction data is used **exclusively** to execute the command or button action you request and return formatted Arcanum content to Discord.

In full compliance with Discord's Developer Terms of Service and Developer Policy:

- We **never** sell, rent, license, trade, or commercialize Discord API data or user information.
- We **never** disclose data to advertisers, ad networks, or data brokers, and we do not track or profile users.
- We **never** use Discord user data, commands, or interactions to train artificial intelligence (AI) or machine learning models.

## 4. Third-Party Services and Data Sharing

WoBBot interacts with the following external systems strictly as needed to operate:

- **Discord:** All interactions, slash commands, embeds, and button events are transmitted through the Discord API and Gateway and are subject to [Discord's Privacy Policy](https://discord.com/privacy).
- **Arcanum (`wob.coppermind.net`):** Operated by 17th Shard. When you invoke `/wob` or `/wobs`, WoBBot forwards **only** the entry ID or search query to the Arcanum API over HTTPS. **No Discord User IDs, usernames, server IDs, or channel IDs are sent to Arcanum.** Please note that Arcanum's web server and CDN/proxy infrastructure may record standard HTTP request logs (including the requested API path and search query), so you should avoid including personal or sensitive information in search queries.
- **Hosting Infrastructure:** The official WoBBot container runs on 17th Shard's hosting infrastructure, communicating outbound over encrypted connections (`HTTPS` / `WSS`).
- **Legal Compliance:** We may disclose information if strictly required to do so by applicable law or valid legal process; however, because WoBBot does not persistently store user data, there is ordinarily no stored user data in our possession to disclose.

## 5. Data Retention and Deletion

- **No Persistent Retention:** Because WoBBot maintains no database or persistent storage, user data is not retained after an interaction finishes.
- **In-Memory Search Sessions:** Active `/wobs` pagination state exists only in volatile memory and is cleared immediately when you click Confirm (`✓`) or Delete (`✖`), or upon Bot restart.
- **Deleting Bot Messages in Discord:** You (or a server moderator with the `Manage Messages` permission) can delete any response posted by WoBBot at any time by clicking the `✖` button on the message or using Discord's standard message deletion controls.
- **Stopping Interaction:** Server administrators may remove WoBBot from their server at any time to immediately stop all further interactions.
- **Privacy Rights and Deletion Requests:** Depending on your jurisdiction (including under the GDPR, UK GDPR, CCPA/CPRA, or LGPD), you may have rights to request access to, correction of, or deletion of personal data. Although WoBBot does not persistently store any personal data, you may contact us at any time using the details in Section 10 to confirm that no records are held or to raise any privacy concern, and we will respond promptly.

## 6. Security

We apply reasonable technical and operational safeguards to protect transient traffic and bot operations, including:

- Encrypted transport (`TLS` / `HTTPS` and `WSS`) for all communications with Discord and Arcanum.
- Principle of least privilege: no privileged Discord intents and no database storing personal data.
- Hardened stateless container execution (non-root user, read-only root filesystem, no persistent storage volumes).

## 7. Children's Privacy

WoBBot is intended only for users who meet Discord's minimum age requirements (13 years or older, or the applicable minimum age in their jurisdiction). We do not knowingly collect or store personal data from children or any other users.

## 8. Scope (Official vs. Self-Hosted Instances)

WoBBot is open-source software licensed under AGPL-3.0 ([github.com/17thshard/WoBBot](https://github.com/17thshard/WoBBot)). This Privacy Policy applies **only** to the official WoBBot instance operated by 17th Shard. If you interact with a third-party, self-hosted, or modified instance of WoBBot, please consult that operator's privacy policy.

## 9. Changes to This Privacy Policy

We may update this Privacy Policy from time to time (for example, if new commands or features are introduced). Any changes will be posted to our [GitHub repository](https://github.com/17thshard/WoBBot) with an updated "Last Updated" date. Continued use of WoBBot after updates are published indicates acceptance of the revised policy.

## 10. Contact

If you have questions about this Privacy Policy, wish to submit a privacy or data deletion inquiry, or want to report an issue, please contact the maintainers via:

- **GitHub Issues:** [github.com/17thshard/WoBBot/issues](https://github.com/17thshard/WoBBot/issues)
- **17th Shard Discord Server:** [discord.gg/17thshard](https://discord.gg/17thshard)
- **17th Shard Website:** [17thshard.com](https://www.17thshard.com)
