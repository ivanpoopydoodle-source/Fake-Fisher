package com.example.discordbot;

import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.interactions.commands.build.Commands;

import net.dv8tion.jda.api.interactions.components.buttons.Button;
import net.dv8tion.jda.api.interactions.components.ActionRow;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.HashMap;
import java.util.Map;

public class DiscordBot extends ListenerAdapter {
	private ClaimStorage claimStorage = new ClaimStorage();
	
    public static void main(String[] args) throws Exception {
    	
    	Dotenv dotenv = Dotenv.load();
        String token = dotenv.get("DISCORD_TOKEN"); 
        

        JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.GUILD_MESSAGES, GatewayIntent.MESSAGE_CONTENT)
                .setActivity(Activity.playing("/fish"))
                .addEventListeners(new DiscordBot())
                .build();
    }
//
    public void onReady(ReadyEvent event) {
    	 event.getJDA().getGuilds().forEach(guild -> {
    	        System.out.println("Connected to guild: " + guild.getName() + " (ID: " + guild.getId() + ")");
    	        
    	  
    	            guild.updateCommands().addCommands(
    	                Commands.slash("ping", "Replies with Pong!"),
    	                Commands.slash("fish", "fishhh"),
    	                Commands.slash("daily", "Claim your daily reward.")
    	            ).queue();
    	
    	            System.out.println("Slash commands registered (guild scope).");
    	 
    	    });
    }
    
//    @Override
//    public void onMessageReceived(MessageReceivedEvent event) {
//        if (event.getAuthor().isBot()) return;
//
//        if (event.getMessage().getContentRaw().equalsIgnoreCase("!ping")) {
//            event.getChannel().sendMessage("Pong!").queue();
//        }
//    }
    
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
    	EmbedBuilder embed = new EmbedBuilder();
    	

        Button returnButton = Button.secondary("Return", "Return");
        Button backButton = Button.secondary("Back", "Back");
        
        
        if (event.getName().equals("ping")) {
            event.reply("Pong!").queue();
        }
        if(event.getName().equals("fish")) {
        	event.reply("Imagine thinking this was the real bot").queue();
        }
//        if(event.getName().equals("daily")) {
//        	embed.setDescription(":x:Daily reward on cooldown! **(18h 42m 46s)**");
//        	embed.setColor(0x00FFFF);
//        	
//        	Button returnButton = Button.secondary("Return", "return to profile");
//            Button backButton = Button.secondary("Back", "go back");
//            
//        	event.replyEmbeds(embed.build())
//        	 .addActionRow(returnButton, backButton)
//        	 .queue();
//        }
        if (event.getName().equals("daily")) {
            String userId = event.getUser().getId();
            long now = System.currentTimeMillis();

            Long lastClaim = claimStorage.getLastClaim(userId);
            long cooldownMillis = 18 * 60 * 60 * 1000; // 18 hours

            if (lastClaim != null && now - lastClaim < cooldownMillis) {
                long timeLeft = cooldownMillis - (now - lastClaim);
                long hours = timeLeft / (1000 * 60 * 60);
                long minutes = (timeLeft / (1000 * 60)) % 60;
                long seconds = (timeLeft / 1000) % 60;
                
                embed.setDescription(":x: Daily reward on cooldown! **(" + hours + "h " + minutes + "m " + seconds + "s)**");
                embed.setColor(0x00FFFF);

                event.replyEmbeds(embed.build())
           	 	.addActionRow(returnButton, backButton)
                .queue();
            } else {
                // Allow claim
                claimStorage.setLastClaim(userId, now);

                embed.setDescription(":white_check_mark: You claimed your daily reward!");
                embed.setColor(0x00FF00);
             
             
                event.replyEmbeds(embed.build())
           	 	.addActionRow(returnButton, backButton)
           	 	.queue();
            }
        }

    }
}
