package com.hurricane.model;

import java.time.LocalDateTime;

// One message between a household and the volunteer helping them
public class Message {
	private final String sender;
	private final String text;
	private final LocalDateTime sentAt;

	// Makes a message from the sender's username
	public Message(String sender, String text, LocalDateTime sentAt) {
		this.sender = sender;
		this.text = text;
		this.sentAt = sentAt;
	}

	// Username of who sent it
	public String getSender() {
		return sender;
	}

	// What it says
	public String getText() {
		return text;
	}

	// When it was sent
	public LocalDateTime getSentAt() {
		return sentAt;
	}
}
