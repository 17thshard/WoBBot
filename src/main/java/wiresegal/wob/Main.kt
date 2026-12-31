package wiresegal.wob

import dev.kord.common.Color
import dev.kord.common.entity.Snowflake
import dev.kord.core.Kord
import dev.kord.core.behavior.interaction.respondEphemeral
import dev.kord.core.behavior.interaction.respondPublic
import dev.kord.core.entity.interaction.ChatInputCommandInteraction
import dev.kord.core.event.interaction.ActionInteractionCreateEvent
import dev.kord.core.on
import dev.kord.rest.builder.component.actionRow
import dev.kord.rest.builder.interaction.string
import dev.kord.rest.builder.message.EmbedBuilder
import dev.kord.rest.request.KtorRequestException
import wiresegal.wob.palanaeum.ARCANUM_COLOR
import wiresegal.wob.palanaeum.ARCANUM_ICON
import wiresegal.wob.palanaeum.ARCANUM_NAME
import wiresegal.wob.palanaeum.ARCANUM_URL
import wiresegal.wob.palanaeum.WOB_COMMAND
import wiresegal.wob.palanaeum.handleRerollEvents
import wiresegal.wob.palanaeum.searchWoB
import wiresegal.wob.palanaeum.showRandomWoB
import wiresegal.wob.palanaeum.showWoB
import wiresegal.wob.utils.deleteButton
import wiresegal.wob.utils.embed
import wiresegal.wob.utils.handleSearchEvents
import java.lang.System.getenv
import kotlin.system.exitProcess

private const val SOURCE_URL = "https://github.com/17thshard/WoBBot"
private const val ISSUES_URL = "https://github.com/17thshard/WoBBot/issues"
private const val TOS_URL = "https://github.com/17thshard/WoBBot/blob/master/TERMS_OF_SERVICE.md"
private const val PRIVACY_URL = "https://github.com/17thshard/WoBBot/blob/master/PRIVACY_POLICY.md"
private const val DISCORD_URL = "https://discord.gg/17thshard"

suspend fun main() {
	val discordToken = getenv("DISCORD_TOKEN")
	if (discordToken == null) {
		println("The bot can't run without a token! Please provide it through the environment variable DISCORD_TOKEN.")
		exitProcess(1)
	}
	val testGuildId = getenv("TEST_GUILD")?.let { Snowflake(it) }
	
	val client = Kord(discordToken)
	
	val commandData = [
		InputCommandData(WOB_COMMAND, "Show a specific $ARCANUM_NAME entry.") {
			string("entry", "URL or ID of entry to show.") { required = true }
			
			handle {
				showWoB(interaction)
			}
		},
		
		InputCommandData("${WOB_COMMAND}s", "Search through a list of $ARCANUM_NAME entries.") {
			string("query", "Query to search for. (See site help page for advanced options.)") { required = true }
			// todo: implement other parameters like tags
			
			handle {
				searchWoB(interaction)
			}
		},
		
		InputCommandData("${WOB_COMMAND}random", "Show a random $ARCANUM_NAME entry.") {
			handle {
				showRandomWoB(interaction)
			}
		},
		
		InputCommandData("${WOB_COMMAND}about", "Show information about WoBBot.") {
			handle {
				showAbout(interaction)
			}
		},
	]
	
	if (testGuildId != null) {
		println("Registering commands on test guild")
		client.createGuildApplicationCommands(testGuildId) {
			commandData.forEach { cmd -> cmd.addTo(this) }
		}
	} else {
		println("Registering commands globally")
		client.createGlobalApplicationCommands {
			commandData.forEach { cmd -> cmd.addTo(this) }
		}
	}
	
	client.on<ActionInteractionCreateEvent> {
		try {
			handleCommandEvents()
			handleSearchEvents()
			handleRerollEvents()
		} catch (exception: Exception) {
			val messageContent = "Encountered an unexpected problem, please send the information below to the developer."
			val messageEmbed = EmbedBuilder().apply {
				color = Color(0xFF0000)
				description = "```" + exception.stackTraceToString().take(EmbedBuilder.Limits.description - 6) + "```"
			}
			try {
				interaction.respondEphemeral {
					content = messageContent
					embed(messageEmbed)
				}
			} catch (_: KtorRequestException) {
				// might throw if the interaction has already been replied to,
				// but the reason we're deferring is to buy time TO check that,
				// so here we just ignore the exception and hope that was it
				kord.rest.interaction.createFollowupMessage(client.selfId, interaction.token, ephemeral = true) {
					content = messageContent
					embed(messageEmbed)
				}
			}
		}
	}
	
	println("Logging in")
	client.login()
}

private suspend fun showAbout(interaction: ChatInputCommandInteraction) {
	val aboutEmbed = EmbedBuilder().apply {
		title = "About WoBBot"
		color = ARCANUM_COLOR
		thumbnail {
			url = ARCANUM_ICON
		}
		description = "WoBBot is a Discord bot maintained by **17th Shard** for looking up, searching, " +
			"and sharing entries from [$ARCANUM_NAME]($ARCANUM_URL)."
		field {
			name = "Commands"
			value = """
				- `/$WOB_COMMAND` — Show a specific $ARCANUM_NAME entry by URL or ID
				- `/${WOB_COMMAND}s` — Search through $ARCANUM_NAME entries
				- `/${WOB_COMMAND}random` — Show a random $ARCANUM_NAME entry
				- `/${WOB_COMMAND}about` — Show information about WoBBot
			""".trimIndent()
		}
		field {
			name = "Source Code"
			value = "Open source under the AGPL-3.0 license on [GitHub]($SOURCE_URL)."
		}
		field {
			name = "Contact & Support"
			value = "Reach the creators on the [17th Shard Discord]($DISCORD_URL) or report issues on [GitHub Issues]($ISSUES_URL)."
		}
		field {
			name = "Legal"
			value = "[Terms of Service]($TOS_URL) | [Privacy Policy]($PRIVACY_URL)"
		}
		footer {
			text = "Entries may contain spoilers. WoBBot does not store any user, server, or message data."
		}
	}
	
	interaction.respondPublic {
		embed(aboutEmbed)
		actionRow {
			deleteButton("wiresegal.wob.${interaction.id}", interaction.user.id)
		}
	}
}
