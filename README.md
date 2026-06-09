## Network File-Sharing chat System (Java)
### Overview
This project is a multi-client network chat system with file sharing, implemented using Java sockets, MUltithreading and Object Serialization.
The system allows multiple users to:
* connect to a central server
* send public chat message
* send private messages
* request the list of online users
* transfer files to other users

communication between client and server is implemented using Java Object Streams(`ObjectInputStream` / `ObjectOutputStream`) so that structured objects can be transferred directly over the network.

The project is structures as a client-server architecture and divided into three logical packages :

```
common   → shared message objects
server   → server‑side logic
client   → client application
```
**The goal of this repo is to provide a complete reference implementation(Solution)**
**derive an educational version with TODO sections**

### System Architecture
the system follows a typical multi-threaded server architecture:
1. The **ChatServer** listens for incoming socket connections
2. When a client connects, the server creates a **ClientSession thread**
3. Each session handles communication with exactly on client.
4. A shared UserManager keeps track of currently connected users.
5. Messages and files are exchanged as **Serialized objects**

**High-level flow:**
```
Client → Socket → Server
             ↓
        ClientSession (Thread)
             ↓
         UserManager
             ↓
        Broadcast / Routing
             ↓
           Clients
```

### Message Protocol
All communications uses serialized Java objects.
Two message classes are used:
#### ChatMessage
Used for textual communications such as:
* login requests
* public messages
* private messages
* user list requests
* server notifications

#### FileMessage
Used for transferring files between users.
The file is transmitted as a `byte[]`.

### Package Structure
```
com.university.chat
│
├── common
│
├── server
│
└── client
```
Each package has a clear responsibility which is described below.

---
### Common Package
This package contains shared classes used by both the client and the server.

These classes define the communication protocol.

#### MessageType
An `enum` that defines all message categories used in the system.

Typical values include:
* LOGIN
* LOGIN_SUCCESS
* LOGIN_FAILED
* PUBLIC_MESSAGE
* PRIVATE_MESSAGE
* USER_LIST

using an enum ensures that both the server and client interpret messages consistently.

#### ChatMessage
A serializable class for the text-based communication.
Typical fields include:
* message type
* sender username
* receiver username (optional for private Message)
* message content

This class is used for:
* login requests
* public chat messages
* private messages
* server responses
* user list requests

#### FileMessage
A Serializable class used for file transfer.
Important fields:
* sender username
* receiver username
* filename
* file data(`byte[]`)
---
### Server Package
This package implements the server-side logic of the chat system.

#### ChatServer
This is the main entry point of the server application.

**Responsibilities :**
* open a `ServerSocket`
* listen for incoming client connections
* create a new `ClientSession` thread for each connected client
* maintain a shared `userManager`

**Typical flow:**
1. Start Server
2. Wait for client connections
3. Accept socket
4. Create `ClientSession`
5. Start a new Thread

### ClientSession
Represents one connected client.

Each client connection runs inside its own thread.

**Responsibilities :**
* receive objects from the client
* interpret incoming messages
* forward messages to other users
* handle file transfer
* manage login state

**Important behaviors :**
* Processes `ChatMessage` objects
* Processes `FileMessage` objects
* Broadcasts public messages
* Routes private messages
* Sends responses back to the client

This class is effectively the core communication handler of the system.

### UserManager
Responsible for managing online users.
Internally it uses a thread-safe structure such as :
`ConcurrentHashMap<String, ClientSession>`

**Key responsibilities :**
* register new users
* prevent duplicate usernames
* remove the list of online users
* provide access to a user's session for message routing

This class acts as the central registry of active connections.

### FileManager
Responsible for server-side file storage.
When a user logs in, the server creates a directory structure for that user.

Typical structure:
```
server_data/

   username/
       sent/
       received/
```

**Responsibilities :**
* creates user directories
* determine file paths
* store sent files
* store received files

Files transferred between users are saved on the server for record keeping.

---
### Client Package
This package implements the client application

A client connects to the server and allows the user to interact with the system.

---

### ChatClient
this is the main client program

**Responsibilities :**
* connect to the server socket
* create input/output objects streams
* send commands to the server
* read user input from the console
* convert commands into message objects

Example :
```
/msg hello <#receiver_username>   ==> PRIVATE_MESSAGE

/users ==> USER_LIST

/sendfile <#receiver_username> <filepath>   ==> FILE_TRANSFER
```
The client converts these commands into the appropriate message objects.

---
### ServerListener
A dedicated listener thread that continuously messages from the server.

**Responsibilities :**
* read objects from the socket
* display incoming chat messages
* handle server notifications
* receive incoming files

**This separation ensures that :**
* The client can send messages
* while simultaneously receiving messages

without blocking the main input thread.

---

### Threading Model
The system uses multithreading on both sides.

#### Server:
* one thread per client connection (`ClientSession`)

#### Client:
* main thread ⇒ user input
* listener thread ⇒ server messages 

This design allows simultaneously communication between multiple users.

---

### File Transfer Flow
1. Client reads file from disk
2. File converted to `byte[]`
3. `FileMessage` object created
4. Objects sent to server
5. Server stores file on disk
6. Server forwards the file to the receiver

---

### Running the System

#### Start the server
```
java com.university.chat.server.ChatServer
```

#### Start a Client
```
java com.university.chat.client.ChatClient
```
Multiple clients can be started to simulate a multi-user environment.