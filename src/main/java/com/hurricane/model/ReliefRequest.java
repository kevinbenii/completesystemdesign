package com.hurricane.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/** Victim help request */
public class ReliefRequest {
	private UUID id;
	private Location location;
	private ReliefRequestStatus status;
	private String subject;
	private String body;
	private ArrayList<Skill> requiredSkills;
	private Victim requester;
	private Volunteer assignedVolunteer;
	//null until a shelter is picked
	private String destinationShelterId;
	private int peopleCount;
	private boolean needsMedical;
	private String medicalNote;
	private ArrayList<Pet> pets;
	//When it was submitted, or null for older saved requests that never recorded it
	private LocalDateTime createdAt;
	//Messages between the household and its volunteer, oldest first
	private ArrayList<Message> messages = new ArrayList<Message>();

	/** Makes an open request */
	public ReliefRequest(Location location, String subject, String body, ArrayList<Skill> requiredSkills, Victim requester) {
		this.id = UUID.randomUUID();
		this.location = location;
		this.subject = subject;
		this.body = body;
		this.requiredSkills = requiredSkills;
		this.requester = requester;
		this.status = ReliefRequestStatus.OPEN;
		this.peopleCount = 1;
		this.medicalNote = "";
		this.pets = new ArrayList<Pet>();
		this.createdAt = LocalDateTime.now();
	}

	/** Id */
	public UUID getId() {
		return id;
	}

	/** Restores a saved id */
	public void setId(UUID id) {
		this.id = id;
	}

	/** Location */
	public Location getLocation() {
		return location;
	}

	/** Status */
	public ReliefRequestStatus getStatus() {
		return status;
	}

	/** Subject */
	public String getSubject() {
		return subject;
	}

	/** Body */
	public String getBody() {
		return body;
	}

	/** Skills needed */
	public ArrayList<Skill> getRequiredSkills() {
		return requiredSkills;
	}

	/** Victim who asked */
	public Victim getRequester() {
		return requester;
	}

	/** Assigned volunteer, or null */
	public Volunteer getAssignedVolunteer() {
		return assignedVolunteer;
	}

	/** Sets the volunteer */
	public void setAssignedVolunteer(Volunteer volunteer) {
		this.assignedVolunteer = volunteer;
	}

	/** Shelter the group is going to */
	public String getDestinationShelterId() {
		return destinationShelterId;
	}

	/** Sets the shelter the group is going to */
	public void setDestinationShelterId(String shelterId) {
		this.destinationShelterId = shelterId;
	}

	/** Prints the request */
	public void display() {
		System.out.println(subject);
		System.out.println(body);
	}

	/** Within radius miles */
	public boolean isNear(Location targetLocation, double radius) {
		return location.distanceTo(targetLocation) <= radius;
	}

	/** True if it needs that skill */
	public boolean needsSkill(Skill skill) {
		return requiredSkills.contains(skill);
	}

	/** Sets the status */
	public void setStatus(ReliefRequestStatus status) {
		this.status = status;
	}

	/** Number of people */
	public int getPeopleCount() {
		return peopleCount;
	}

	/** Sets the number of people */
	public void setPeopleCount(int peopleCount) {
		this.peopleCount = peopleCount;
	}

	/** True if medical care is needed */
	public boolean needsMedical() {
		return needsMedical;
	}

	/** Medical need, or empty if none */
	public String getMedicalNote() {
		return medicalNote;
	}

	/** Sets the medical need */
	public void setMedical(boolean needsMedical, String medicalNote) {
		this.needsMedical = needsMedical;
		this.medicalNote = medicalNote;
	}

	// When it was submitted, or null if unknown
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	// Restores a saved submit time
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	// Messages between the household and its volunteer, oldest first
	public ArrayList<Message> getMessages() {
		return messages;
	}

	// Adds a message to the end of the conversation
	public void addMessage(Message message) {
		messages.add(message);
	}

	/** Pets in the group */
	public ArrayList<Pet> getPets() {
		return pets;
	}

	/** Adds a pet */
	public void addPet(Pet pet) {
		pets.add(pet);
	}
}
