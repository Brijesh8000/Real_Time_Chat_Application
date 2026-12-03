package com.chat_app.Real_Time_Chat_Application.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer{
	 @Value("${app.frontend-url:http://localhost:5173}")
	    private String frontendUrl;

	@Override
     public void configureMessageBroker(MessageBrokerRegistry config) {
    	 config.enableSimpleBroker("/topic");
         // /topic/messages
    	 
    	 config.setApplicationDestinationPrefixes("/app");
    	 
    	 // /app/chat
         // server-side: @MessagingMapping("/chat)
     }
	
	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		registry.addEndpoint("/chat")
		.setAllowedOrigins("http://localhost:5173")
		.withSockJS();
		
		 registry.addEndpoint("/chat-ws")
         .setAllowedOriginPatterns(frontendUrl);
		
	}
	// /chat endpoint par connection apka establish hoga
}
