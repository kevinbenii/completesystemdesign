package com.hurricane.model;

import java.util.ArrayList;

/** Person who helps */
public class Volunteer extends User {
	private ArrayList<Skill> skills;
	//How far they will travel, in miles
	private int travelMiles = 10;
	//False when they have paused new matches
	private boolean availableToday = true;

	/** Makes a volunteer */
	public Volunteer(String username, String password, String phoneNumber, Location location, ArrayList<Skill> skills) {
		super(username, password, phoneNumber, location);
		this.skills = skills;
	}

	/** Their skills */
	public ArrayList<Skill> getSkills() {
		return skills;
	}

	/** How far they will travel, in miles */
	public int getTravelMiles() {
		return travelMiles;
	}

	/** Sets how far they will travel, in miles */
	public void setTravelMiles(int travelMiles) {
		this.travelMiles = travelMiles;
	}

	/** True if they can take new requests today */
	public boolean isAvailableToday() {
		return availableToday;
	}

	/** Sets if they can take new requests today */
	public void setAvailableToday(boolean availableToday) {
		this.availableToday = availableToday;
	}

	/** Adds a skill */
	public void addSkill(Skill skill) {
		skills.add(skill);
	}

	/** Takes an open request, false if it can't be taken */
	public boolean volunteerForRequest(ReliefRequest request) {
		if (request == null || request.getStatus() != ReliefRequestStatus.OPEN)
			return false;
		request.setAssignedVolunteer(this);
		request.setStatus(ReliefRequestStatus.ASSIGNED);
		return true;
	}

	/** Marks a request resolved */
	public void completeRequest(ReliefRequest request) {
		request.setStatus(ReliefRequestStatus.RESOLVED);
	}
}
