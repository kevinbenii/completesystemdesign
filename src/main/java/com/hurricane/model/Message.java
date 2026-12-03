package com.hurricane.model;

import java.time.LocalDateTime;

// One message between a household and the volunteer helping them
public class Message {
	private final String sender;
	private final String text;
	private final LocalDateTime sentAt;
	//True once the person it was sent to has opened the conversation
	private boolean read;

	// Makes a new, unread message from the sender's username
	public Message(String sender, String text, LocalDateTime sentAt) {
		this(sender, text, sentAt, false);
	}

	// Makes a message with a saved read state
	public Message(String sender, String text, LocalDateTime sentAt, boolean read) {
		this.sender = sender;
		this.text = text;
		this.sentAt = sentAt;
		this.read = read;
	}

	// True once the person it was sent to has seen it
	public boolean isRead() {
		return read;
	}

	// Marks it as seen by the person it was sent to
	public void markRead() {
		read = true;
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
