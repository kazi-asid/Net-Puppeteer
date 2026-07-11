# Net-Puppeteer
A Java-based remote desktop application that enables real-time screen sharing and remote mouse control using TCP sockets, Java Robot API, multithreading, and Swing. Built to explore networking, concurrency, and system programming concepts.
---

## Project Overview

Net-Puppeteer is a custom remote desktop application developed in Java that enables one computer to securely view and control another computer over a TCP/IP network. The project is inspired by popular remote desktop software such as TeamViewer and AnyDesk, but it is built entirely from scratch using Core Java without relying on external frameworks.

The primary objective of this project is to gain a practical understanding of low-level networking, socket communication, multithreading, image processing, GUI development, and operating system automation. Instead of focusing solely on the final product, this project emphasizes the implementation of the underlying technologies that make remote desktop applications work.

The application follows a Client-Server architecture. The server continuously captures its screen using Java's Robot API and streams the captured frames to the connected client. Simultaneously, the client transmits mouse events back to the server, allowing the remote machine to be controlled in real time. To ensure reliable image transmission over TCP, a custom packet framing mechanism was implemented, where each image is preceded by its size before being transmitted.

This project is currently under active development. The existing implementation successfully supports live screen sharing and remote mouse control, while additional features such as keyboard input, file transfer, authentication, encryption, and performance optimizations are planned for future releases.
---

## Key Features

The current implementation of Net-Puppeteer includes the following features:

- **Real-Time Screen Sharing** – Continuously captures the server's screen and streams it to the connected client over a TCP connection.

- **Remote Mouse Control** – Allows the client to move the remote cursor and perform left and right mouse click operations.

- **Client-Server Architecture** – Designed using a dedicated server and client model for bidirectional communication.

- **Reliable Image Transmission** – Uses a custom packet framing protocol by transmitting the image size before the image data, preventing TCP stream corruption.

- **Multithreaded Communication** – Handles screen streaming and remote command execution simultaneously using separate threads.

- **Java Robot API Integration** – Utilizes the Robot class for screen capturing and executing mouse events on the remote machine.

- **Swing-Based User Interface** – Displays the remote screen through a lightweight Java Swing application.

- **Cross-Platform Implementation** – Developed using Core Java, making the application portable across different operating systems with minimal changes.

- **Optimized Streaming Loop** – Continuously transmits screenshots while maintaining a smooth update rate using controlled frame timing.
---

# 🏗️ System Architecture

Net-Puppeteer follows a **Client-Server architecture** where two independent Java applications communicate over a TCP/IP socket connection.

The architecture is designed to support full-duplex communication, allowing the server to continuously stream screen data while simultaneously receiving remote control commands from the client.

### Server

The server application runs on the target machine and is responsible for:

- Listening for incoming client connections.
- Capturing the entire screen using Java's `Robot` API.
- Converting each screenshot into a compressed JPEG byte array.
- Sending the image size followed by the image data to the client.
- Receiving remote mouse commands from the client.
- Executing mouse movement and click events on the local machine.

### Client

The client application runs on the controller machine and is responsible for:

- Establishing a TCP connection with the server.
- Receiving the live screen stream.
- Reconstructing images from the received byte stream.
- Displaying the remote desktop using a Java Swing interface.
- Capturing local mouse events.
- Sending mouse movement and click commands back to the server.

### Communication Flow

```
+---------------------+             TCP/IP Socket             +----------------------+
|       Client        |  <------------------------------->   |        Server        |
|---------------------|                                       |----------------------|
| Swing GUI           |                                       | ServerSocket         |
| Display Remote View |                                       | Robot Screen Capture |
| Mouse Events        |                                       | Mouse Execution      |
| Command Sender      |                                       | Image Streaming      |
+---------------------+                                       +----------------------+
```

The communication protocol uses **custom packet framing**, where every image is transmitted with its size before the actual image bytes. This ensures that the client always reconstructs complete image frames correctly without TCP stream corruption.
---

# ⚙️ How It Works

The execution flow of Net-Puppeteer consists of two independent Java applications: the **Server** and the **Client**, which communicate over a TCP socket connection.

### Step 1 – Server Initialization

The server starts by opening a `ServerSocket` and waits for an incoming client connection. Once a client connects successfully, separate input and output streams are established for bidirectional communication.

### Step 2 – Screen Capture

Using Java's `Robot` API, the server continuously captures the entire desktop screen. Each screenshot is compressed into JPEG format and converted into a byte array before transmission.

### Step 3 – Packet Framing

To ensure reliable image transmission over TCP, each frame is sent using a custom protocol:

1. Send the image size (integer).
2. Send the corresponding image bytes.

This prevents packet boundary issues that commonly occur in continuous TCP streams.

### Step 4 – Image Reconstruction

The client first reads the image size, allocates an appropriate byte array, and receives the complete image using `readFully()`. The received bytes are then reconstructed into a `BufferedImage` and displayed inside the Swing interface.

### Step 5 – Remote Mouse Events

The client continuously listens for local mouse movement and mouse click events.

Whenever the user performs an action, the client sends a command packet containing:

- Command Type
- X Coordinate / Mouse Button
- Y Coordinate

### Step 6 – Remote Execution

The server receives these command packets in a dedicated thread and executes the corresponding mouse operations using Java's `Robot` API without interrupting the ongoing screen streaming process.

### Step 7 – Continuous Communication

Screen streaming and command execution run simultaneously, enabling real-time remote desktop interaction through full-duplex communication.
---

# 🛠️ Technologies Used

Net-Puppeteer is built entirely using the Java ecosystem and several core libraries provided by the Java Standard Library.

| Technology | Purpose |
|------------|---------|
| **Java** | Primary programming language used to develop the entire application. |
| **TCP/IP Socket Programming** | Establishes reliable communication between the client and the server. |
| **ServerSocket & Socket** | Creates and manages network connections. |
| **DataInputStream / DataOutputStream** | Transfers images and remote control commands efficiently over the network. |
| **Java Robot API** | Captures the server's screen and executes remote mouse actions. |
| **Java Swing** | Builds the graphical user interface for displaying the remote desktop. |
| **ImageIO** | Encodes screenshots into JPEG format and decodes received image data. |
| **BufferedImage** | Stores and processes captured screen images before transmission. |
| **ByteArrayOutputStream** | Converts captured screenshots into byte arrays for network transfer. |
| **Multithreading** | Enables simultaneous screen streaming and command handling without blocking either operation. |
---

# 📂 Project Structure

The project is organized into two independent Java applications that communicate with each other over a TCP/IP connection.

```
Net-Puppeteer/
│
├── Client.java          # Controller application
│   ├── Connects to the server
│   ├── Receives live screen frames
│   ├── Displays the remote desktop using Swing
│   ├── Captures mouse movements and clicks
│   └── Sends remote commands to the server
│
├── Server.java          # Target machine application
│   ├── Waits for incoming client connections
│   ├── Captures the desktop screen
│   ├── Streams screenshots to the client
│   ├── Receives remote mouse commands
│   └── Executes mouse events using Java Robot API
│
└── README.md            # Project documentation
```

The project follows a clear separation of responsibilities, where the **Server** is responsible for screen capturing and command execution, while the **Client** focuses on displaying the remote desktop and transmitting user input. This modular structure improves readability, maintainability, and future scalability of the application.
---

# 🚧 Challenges Faced & Solutions

During the development of Net-Puppeteer, several real-world networking and operating system challenges were encountered. Solving these issues significantly improved the reliability of the application and provided valuable hands-on experience with Java networking and system programming.

### 1. Port Binding Conflict

**Challenge**

Initially, the server was configured to listen on port **5000**. However, on macOS, the application failed to start because the port was already occupied by a system service.

**Solution**

The server and client were updated to use an available port (**9999**), eliminating the binding conflict.

---

### 2. Connection Refused Error

**Challenge**

The client was unable to establish a connection because different port numbers were accidentally used on the server and client.

**Solution**

Both applications were configured to use the same port number, ensuring successful socket communication.

---

### 3. Screen Capture Permission

**Challenge**

The application displayed blank frames because macOS blocked screen capture for Java applications.

**Solution**

Screen Recording permission was granted through the operating system settings, allowing the Robot API to capture the desktop successfully.

---

### 4. TCP Stream Corruption

**Challenge**

Images transmitted continuously over TCP occasionally became corrupted because frame boundaries were not preserved.

**Solution**

A custom packet framing protocol was implemented. Before sending each image, the server first transmits its size, allowing the client to receive complete image data using `readFully()` before reconstruction.

---

### 5. Simultaneous Streaming and Remote Control

**Challenge**

Using a single execution flow for both screen streaming and command processing caused communication bottlenecks.

**Solution**

A dedicated thread was introduced to process incoming mouse commands independently while the main thread continuously streamed screen frames, enabling smooth full-duplex communication.

---

These challenges provided practical experience in socket programming, debugging distributed applications, multithreading, and designing reliable communication protocols.
---

# 🚀 Future Enhancements

Net-Puppeteer is currently under active development. The current implementation demonstrates the core concepts of remote desktop communication, while several advanced features are planned to improve functionality, security, performance, and user experience.

The following enhancements are part of the project's development roadmap:

### Remote Control

- Full keyboard input support
- Mouse drag-and-drop functionality
- Mouse wheel (scroll) support
- Keyboard shortcut handling

### Performance & Streaming

- Dynamic screen scaling based on client resolution
- Adjustable image quality and compression
- Improved frame rate optimization
- Reduced network bandwidth consumption
- Adaptive streaming based on network speed

### Security

- User authentication before establishing a connection
- Password-protected remote sessions
- End-to-end encrypted communication
- Secure command validation

### File & Clipboard Sharing

- File transfer between client and server
- Clipboard synchronization
- Drag-and-drop file support

### User Interface

- Improved graphical user interface
- Connection status indicators
- Screen resolution selection
- Full-screen viewing mode
- Dark mode support

### Scalability

- Support for multiple simultaneous clients
- Better session management
- Cross-platform compatibility testing
- Modular codebase for easier maintenance and future extensions

The long-term objective of this project is to evolve Net-Puppeteer into a more feature-rich and reliable remote desktop solution while continuing to explore advanced concepts in computer networking, concurrent programming, and distributed systems.
---

# 📊 Project Status

**Current Status:** Active Development

Net-Puppeteer has successfully achieved its core objective of establishing a functional remote desktop communication system. The current version supports real-time screen streaming and remote mouse control through a custom TCP-based client-server architecture.

### Current Progress

- ✅ Live screen sharing
- ✅ Remote mouse movement
- ✅ Left and right mouse click support
- ✅ Multithreaded communication
- ✅ Custom packet framing for reliable image transmission
- ✅ Swing-based remote desktop viewer

### Ongoing Development

The project is actively being improved with a focus on implementing keyboard control, enhancing streaming performance, strengthening security, and expanding overall functionality. Future updates will continue to improve both the user experience and the underlying architecture.

> **Note:** This repository represents an actively evolving project. New features, optimizations, and architectural improvements will be added over time.
---

# 📚 Learning Outcomes

Developing Net-Puppeteer provided valuable hands-on experience in designing and implementing a real-world networking application from scratch. Beyond writing code, the project involved solving practical engineering challenges related to networking, concurrency, operating system behavior, and application architecture.

Throughout the development process, I gained practical knowledge and experience in the following areas:

- Designing and implementing a Client-Server architecture
- Building reliable communication using TCP sockets
- Working with Java's `ServerSocket` and `Socket` APIs
- Implementing multithreaded applications for concurrent task execution
- Using the Java Robot API for desktop automation and screen capture
- Processing and transmitting image data efficiently over a network
- Designing custom communication protocols using packet framing
- Building desktop graphical interfaces with Java Swing
- Debugging real-world networking issues and platform-specific problems
- Understanding operating system permissions and system-level APIs
- Structuring Java projects for maintainability and future scalability
- Improving problem-solving and debugging skills through iterative development

This project strengthened my understanding of Core Java, Computer Networks, Multithreading, and System Programming by applying theoretical concepts to a practical software engineering project.
---

# 👨‍💻 Author

**Kazi Asid Alam**

B.Tech Information Technology Student | Java Developer | Computer Networking Enthusiast

I enjoy building projects that help me explore the practical side of Computer Science, especially in networking, system programming, backend development, and software engineering. Net-Puppeteer is one of my learning-driven projects, developed to understand how remote desktop applications work at a low level.

### Connect with Me

- **GitHub:** https://github.com/kazi-asid
- **LinkedIn:** https://www.linkedin.com/in/kazi-asid

If you have any suggestions, feedback, or would like to collaborate on this project, feel free to connect.
