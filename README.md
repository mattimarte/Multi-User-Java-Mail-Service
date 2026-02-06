# Multi-User Java Mail Service

## Project Overview
This project is a distributed email application that simulates a real-world mail exchange environment. It utilizes **Socket programming** for network communication and a **Client-Server architecture** to handle multiple concurrent users.

The system is designed to manage high-level interactions between users through a centralized server that acts as the postmaster for all message traffic.

## Tech Stack
* **Language:** Java
* **Network:** Java Sockets (TCP)
* **GUI:** JavaFX
* **Data Format:** JSON (for message serialization/deserialization)
* **Concurrency:** Multithreading (to handle multiple client connections simultaneously)

## Architecture & Features
* **Centralized Server:** Collects, stores, and routes emails. It manages the persistent state of user mailboxes.
* **Graphical Client (JavaFX):** A user-friendly desktop interface allowing users to:
    * **Send & Receive:** Send emails to single or multiple recipients.
    * **Manage Inbox:** Reply to, Forward, and Delete messages.
    * **Notifications:** Real-time updates when new mail arrives via persistent socket connections.
* **JSON Protocol:** All data exchanged between client and server is encapsulated in JSON objects, ensuring a structured and extensible communication protocol.

## Key Technical Challenges
* **Concurrency:** Implementing a thread-per-client model on the server to ensure non-blocking operations.
* **Object Serialization:** Using JSON to bridge the gap between Java objects and network streams.
* **UI Responsiveness:** Managing background tasks in JavaFX to keep the interface fluid during network I/O operations.

---
*Developed as part of the Programming III course at the University of Turin (UniTO) together with the following collaborators:*
- *Matteo Marcolin*