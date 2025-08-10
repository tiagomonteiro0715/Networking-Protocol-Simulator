# Networking Protocol Simulator

Final project of the class "Telecomunication systems"

I think the final project got a grade between 11 to 13. Probably 12...

Telecommunications is great, but it wasn’t my main focus during my bachelor’s degree.

I was far more interested in math, physics, control theory, and AI, which I explored extensively through Coursera courses.

---

A comprehensive Java-based simulation environment for studying and implementing various networking protocols, developed as part of the Telecommunications Systems course (2022/2023).

## Project Overview

This project implements a network protocol simulator that allows students to understand, implement, and test different data link layer protocols. 

The simulator provides a virtual network environment where protocols can be tested under various conditions including packet loss, delays, and network congestion.

## Architecture

The project is organized into three main packages:

### 1. **Protocol Package** (`protocol/`)
Contains the implementations of various networking protocols:
- **Base_Protocol**: Abstract base class providing common functionality
- **Utopian_snd/rcv**: Simple ideal protocol (no error handling)
- **Simplex_snd/rcv**: One-way communication protocol
- **StopWait**: Stop-and-Wait protocol with basic error handling
- **GoBackN**: Go-Back-N sliding window protocol
- **GoBackN_FlowC**: Flow-controlled Go-Back-N variant

### 2. **Simulator Package** (`simulator/`)
Core simulation framework components:
- **Frame**: Data structure for network frames
- **Event**: Event management system
- **Log**: Logging interface
- **AckFrameIF/DataFrameIF/NakFrameIF**: Frame type interfaces

### 3. **Terminal Package** (`terminal/`)
User interface and simulation control:
- **Terminal**: Main GUI application
- **Simulator**: Interface for protocol-simulator communication
- **NetworkLayer**: Network layer abstraction
- **Connection**: Network connection management

## Features

- **Multiple Protocol Implementations**: From simple to complex protocols
- **Interactive GUI**: User-friendly interface for configuration and monitoring
- **Real-time Simulation**: Live protocol behavior observation
- **Configurable Parameters**: Adjustable window sizes, timeouts, and sequence numbers
- **Network Simulation**: Virtual network with configurable conditions
- **Logging & Debugging**: Comprehensive logging and debug options
- **Statistics Tracking**: Performance metrics and analysis

## Prerequisites

- **Java Development Kit (JDK)**: Version 8 or higher
- **NetBeans IDE**: For development and building (optional)
- **Network Access**: For distributed simulation capabilities

## Supported Protocols

### **Utopian Protocol**
- **Type**: Ideal protocol (no error handling)
- **Use Case**: Baseline performance measurement
- **Features**: No retransmission, immediate acknowledgment

### **Simplex Protocol**
- **Type**: One-way communication
- **Use Case**: Unidirectional data transfer
- **Features**: No acknowledgment, no flow control

### **Stop-and-Wait Protocol**
- **Type**: Basic error handling
- **Use Case**: Simple reliable communication
- **Features**: Single frame transmission, acknowledgment required

## 📁 Project Structure

```
├── Channel.jar                 # Network channel simulation
├── protocol/                   # Main project directory
│   ├── src/                   # Source code
│   │   ├── protocol/         # Protocol implementations
│   │   ├── simulator/        # Simulation framework
│   │   └── terminal/         # User interface
│   ├── nbproject/            # NetBeans project files
│   └── build.xml             # Build configuration
└── Report/                    # Documentation and reports
```


## 🤝 Contributor

- GitHub: @tiagomonteiro0715
- LinkedIn: [Tiago Monteiro](https://www.linkedin.com/in/tiago-monteiro-/)