# 🔴 MiniRedisServer

A lightweight, multithreaded Redis server implementation written in **Java** from scratch. It speaks the [RESP (REdis Serialization Protocol)](https://redis.io/docs/reference/protocol-spec/) and supports core Redis commands — built as a learning project to understand how Redis works under the hood.

---

## ✨ Features

- **RESP Protocol** — Parses and responds using the real Redis serialization protocol
- **Multithreaded** — Handles multiple concurrent clients using threads
- **Thread-Safe Storage** — Backed by `ConcurrentHashMap` for safe concurrent access
- **Key Expiry** — Supports `EX` (seconds) and `PX` (milliseconds) TTL options on `SET`
- **Passive Expiration** — Expired keys are lazily removed on the next `GET`

## 📦 Supported Commands

| Command | Syntax | Description |
|---------|--------|-------------|
| `PING` | `PING` | Returns `PONG`. Optionally echoes a message. |
| `ECHO` | `ECHO <message>` | Returns the given message. |
| `SET` | `SET <key> <value> [EX seconds \| PX ms]` | Stores a key-value pair, optionally with expiry. |
| `GET` | `GET <key>` | Retrieves the value for a key, or `nil` if missing/expired. |

---

## 🏗️ Architecture

```
┌────────────────────────────────────────────────┐
│                MiniRedisServer                 │
│                                                │
│  ┌──────────┐    ┌────────────────────────┐    │
│  │  Socket   │───▶  Thread (per client)   │    │
│  │ Listener  │    │                        │    │
│  │ port 6379 │    │  ┌──────────────────┐  │    │
│  └──────────┘    │  │   RESP Parser    │  │    │
│                   │  └───────┬──────────┘  │    │
│                   │          ▼              │    │
│                   │  ┌──────────────────┐  │    │
│                   │  │ Command Executor │  │    │
│                   │  └───────┬──────────┘  │    │
│                   └──────────┼──────────────┘    │
│                              ▼                   │
│                   ┌──────────────────────┐       │
│                   │  ConcurrentHashMap   │       │
│                   │    (key → value)     │       │
│                   └──────────────────────┘       │
└────────────────────────────────────────────────┘
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 8+** — to compile and run the server
- **Python 3** *(optional)* — to run the Python test client

### 1. Clone the Repository

```bash
git clone https://github.com/<your-username>/mini-redis-server.git
cd mini-redis-server
```

### 2. Compile

```bash
javac MiniRedisServer.java RedisTestClient.java
```

### 3. Start the Server

```bash
java MiniRedisServer
```

You should see:

```
Redis server started on 6379
```

### 4. Test with a Client

**Using the Java test client:**

```bash
java RedisTestClient
```

Expected output:

```
PING -> +PONG
GET -> $5
```

**Using the Python test client:**

```bash
python test_client.py
```

Expected output:

```
PING -> +PONG
GET -> $6
Shivam
```

**Using `redis-cli`** (if you have Redis installed):

```bash
redis-cli -p 6379
127.0.0.1:6379> PING
PONG
127.0.0.1:6379> SET greeting "Hello, World!"
OK
127.0.0.1:6379> GET greeting
"Hello, World!"
```

---

## 📡 RESP Protocol

This server communicates using RESP (REdis Serialization Protocol). Here's a quick overview of how commands are encoded:

### Request Format (Arrays of Bulk Strings)

```
*<number-of-args>\r\n
$<length-of-arg1>\r\n
<arg1>\r\n
$<length-of-arg2>\r\n
<arg2>\r\n
...
```

### Example — `SET name Shivam`

```
*3\r\n
$3\r\n
SET\r\n
$4\r\n
name\r\n
$6\r\n
Shivam\r\n
```

### Response Types

| Prefix | Type | Example |
|--------|------|---------|
| `+` | Simple String | `+OK\r\n` |
| `-` | Error | `-ERR unknown command\r\n` |
| `$` | Bulk String | `$5\r\nvalue\r\n` |
| `$-1` | Null Bulk String | `$-1\r\n` *(key not found)* |

---

## 📂 Project Structure

```
.
├── MiniRedisServer.java    # Main server — RESP parser, command handler, storage
├── RedisTestClient.java    # Java test client that sends raw RESP commands
├── test_client.py          # Python test client using sockets
└── README.md
```

---

## 🔧 How It Works

1. **Server starts** and listens for TCP connections on port `6379`.
2. **Each client** connection is handed off to a new thread.
3. **RESP parsing** reads the incoming byte stream and extracts command arguments.
4. **Command execution** matches the command name (`PING`, `SET`, `GET`, `ECHO`) and performs the operation.
5. **Storage** uses a `ConcurrentHashMap<String, Value>` where `Value` holds the data and an optional expiry timestamp.
6. **Expiry** is checked lazily — a key is only removed when a `GET` finds it has expired.

---

## 🛣️ Roadmap

Potential features to add in the future:

- [ ] `DEL`, `EXISTS`, `KEYS` commands
- [ ] `INCR` / `DECR` for atomic counters
- [ ] `TTL` / `PTTL` to check remaining time-to-live
- [ ] `MGET` / `MSET` for batch operations
- [ ] Active key expiration (background thread)
- [ ] RDB-style persistence (save/load from disk)
- [ ] `INFO` command for server stats
- [ ] Pub/Sub support

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

<p align="center">
  Built with ☕ Java — for learning how Redis works from the ground up.
</p>
