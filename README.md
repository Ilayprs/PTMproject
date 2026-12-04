# Agent-Based Computation System – Java

A Java project built during my B.Sc. in Computer Science. It is a **publish/subscribe system** in which small computational agents exchange messages through named topics, together with an **HTTP server written from scratch** on top of raw sockets.

## Main components

### Publish/subscribe core
- **`Topic` / `TopicManagerSingleton`** – named message channels, managed through a single shared registry (Singleton pattern). Agents subscribe to topics to receive messages and register as publishers to send them.
- **`Message`** – the message passed between agents, which can also be read as a number.
- **`Agent`** – the common interface for all agents. Examples:
  - `PlusAgent`, `IncAgent` – arithmetic agents
  - `BinOpAgent` – a generic agent that applies any binary operation (`BinaryOperator<Double>`) to the values of two input topics and publishes the result
  - `ParallelAgent` – a wrapper around another agent

### Dynamic configuration
- **`GenericConfig`** reads a configuration file (`simple.conf`) and builds the agents at runtime using **Java Reflection**: every three lines describe an agent's class name, the topics it subscribes to and the topics it publishes to.

### Computation graph
- **`Graph` / `Node`** build a directed graph of agents and topics from the current topic registry, and detect **cycles** in it.

### HTTP server
- **`MyHTTPServer`** – a multithreaded HTTP server built directly on `ServerSocket`. Incoming connections are handled by a **fixed thread pool** (`ExecutorService`).
- **`RequestParser`** – parses raw HTTP requests: method, URI and its segments, query parameters, `Content-Length` and body.
- **`Servlet`** – handlers registered per HTTP method (GET, POST, DELETE) and URI; unknown routes return `404 Not Found`.

## Concepts used

Object-oriented design · interfaces · Singleton · Reflection · generics and functional interfaces · graph algorithms · sockets and HTTP · thread pools and concurrency

## Running

Requires Java 11 or later. From the repository root, compile and run one of the `MainTrain` test programs:

```bash
javac test/*.java
java test.MainTrain5
```
