# Hurricane Relief System
When a hurricane hits, chaos doesn't wait for anyone. Roads close, power goes out, and suddenly thousands of people need the same three things at once: **shelter, supplies, and answers**. Too often, help gets lost somewhere between a frantic phone call, a sticky note, and a spreadsheet nobody can find.

This Java-based project exists to bring order to the storm. The Hurricane Relief System connects people who need help with the resources that can provide it. It tracks active hurricanes, manages shelters and their availability, and organizes relief requests so nothing (and no one) falls through the cracks.

Think of it as **mission control for disaster relief**. Less panic, more coordination: the right help, in the right place, at the right time.

## Requirements
![requirements Document](docs/images/document.png)
 [Requirements Document](docs/requirements.pdf)

![requirements spreadsheet](docs/images/spreadsheet.png) [Requirements Spreadsheet](docs/spreadsheet.pdf)

## Code Design
![uml class diagram](docs/images/uml-class.png) [UML Class Diagram](docs/uml-class-diagram.pdf)

![uml sequence diagram](docs/images/uml-sequence.png) [UML Sequence Diagram 1](docs/sequence1.pdf)

![uml sequence diagram](docs/images/uml-sequence.png) [UML Sequence Diagram 2](docs/sequence2.pdf)

## Prototype
[High Fidelity Prototype (PDF)](docs/prototype.pdf)

## How to Run
### What you need
- Java 21 or newer
- [Maven](https://maven.apache.org/download.cgi)
- A free [openrouteservice](https://openrouteservice.org/dev/#/signup) API key for the map, shelter directions and address lookup. The rest of the app works without it.

### Set the API key
Set `MAP_API_KEY` in the terminal you run the app from.

Windows (PowerShell):
```
$env:MAP_API_KEY = "your-key-here"
```

macOS / Linux:
```
export MAP_API_KEY="your-key-here"
```

In VS Code you can instead put `MAP_API_KEY=your-key-here` in a `.env` file in the project folder and use the **Run App** launch option. The `.env` file is ignored by git.

### Start the app
From the project folder:
```
mvn clean javafx:run
```

### Run the tests
```
mvn test
```

## Project Board
![scrum board](docs/images/scrum.png) [Project Board](https://github.com/users/kevinbenii/projects/2)

## Presentation

[![Presentation Video](docs/images/video.png)Presentation Video](https://youtu.be/tpC1dRwaaWc)

## GUI Walkthrough

[![GUI Walkthrough Video](docs/images/video.png)GUI Walkthrough Video](https://youtu.be/UrnvAgf0Tps)


## Our Team

| Team Members  | Role          |
| ------------- |---------------|
| Jon Luu       | Head Designer |
| Kevin Beni    | Scrum Master  |
| Max Vogel     | Dev Lead      | 




YOUTUBE GUI DEMO LINK: https://youtu.be/vhB4DbnHRXQ
