package com.hurricane.model;

import java.util.ArrayList;
import java.util.UUID;

/** Tracked hurricane */
public class Hurricane {
	private UUID id;
	private Location location;
	private int category;
	private double windSpeed;
	private ArrayList<Location> locationHistory;
	private ArrayList<Victim> affectedVictims;
	//Like "Delia", or empty when the storm has no name yet
	private String name = "";

	/** Makes a hurricane */
	public Hurricane(Location location, int category, double windSpeed) {
		if (category < 1 || category > 5)
			throw new IllegalArgumentException("Category must be 1 to 5");
		if (windSpeed < 0)
			throw new IllegalArgumentException("Wind speed can't be negative");
		this.id = UUID.randomUUID();
		this.location = location;
		this.category = category;
		this.windSpeed = windSpeed;
		this.locationHistory = new ArrayList<Location>();
		this.affectedVictims = new ArrayList<Victim>();
		locationHistory.add(location);
	}

	/** Id */
	public UUID getId() {
		return id;
	}

	/** Restores a saved id */
	public void setId(UUID id) {
		this.id = id;
	}

	// Name, like "Delia", or empty if it has none
	public String getName() {
		return name;
	}

	// Sets the name; null counts as no name
	public void setName(String name) {
		this.name = name == null ? "" : name;
	}

	/** Current location */
	public Location getLocation() {
		return location;
	}

	/** Category */
	public int getCategory() {
		return category;
	}

	/** Wind speed */
	public double getWindSpeed() {
		return windSpeed;
	}

	/** Storm track */
	public ArrayList<Location> getLocationHistory() {
		return locationHistory;
	}

	/** Affected victims */
	public ArrayList<Victim> getAffectedVictims() {
		return affectedVictims;
	}

	/** Moves the storm */
	public void updateData(Location newLocation, int category, double windSpeed) {
		if (newLocation == null || category < 1 || category > 5 || windSpeed < 0)
			return;
		this.location = newLocation;
		this.category = category;
		this.windSpeed = windSpeed;
		locationHistory.add(newLocation);
	}

	/** Last move direction */
	public Vector2 calculateDirection() {
		if (locationHistory.size() < 2)
			return new Vector2(0, 0);
		Location previous = locationHistory.get(locationHistory.size() - 2);
		Location current = locationHistory.get(locationHistory.size() - 1);
		return new Vector2(current.getLongitude() - previous.getLongitude(),
				current.getLatitude() - previous.getLatitude());
	}

	/** Nearby track points */
	public ArrayList<Location> getAffectedArea(double radius) {
		ArrayList<Location> area = new ArrayList<Location>();
		for (Location point : locationHistory) {
			if (point.distanceTo(location) <= radius)
				area.add(point);
		}
		return area;
	}
}
