# 🌐 Client-Server Data Clustering Application

## 📌 Project Overview

This project is a **Client-Server Application** designed to provide **data visualization** and **clustering services** over a network.  
The system is composed of three main components:

- **Server**: A multi-connection Java server that connects to a database, retrieves data, and performs clustering using the **Quality Threshold (QT)** algorithm.  
- **Desktop Client**: A terminal-based Java client that allows users to connect to the server, request data visualizations, and execute clustering tasks.  
- **Android Application**: A mobile client that provides a graphical interface to interact with the server and use its services.  

The project was developed as part of an educational assignment to explore **network programming**, **data clustering algorithms**, and **multi-platform client development**.

## ⚙️ Functionalities

* **Server-Side**
  - Multi-client connection handling
  - Database data fetching and visualization
  - Clustering using **Quality Threshold Algorithm** with customizable radius
  - Serialization and deserialization of computed clusters

* **Desktop Client**
  - Terminal-based user interface
  - Remote connection to the server
  - Request and display of clustering results
  - Load previously serialized clusters

* **Android Application**
  - Mobile connection to the server
  - Interactive navigation for requesting services
  - Data visualization and clustering result presentation

## 🛠️ Technologies Used

* **Java**: main language for server and desktop client
* **Android (Java/Kotlin)**: for the mobile client
* **SQLite/MySQL**: database storage and retrieval
* **ExecutorService / Threads**: concurrency and connection handling
* **Git & GitHub**: version control and collaboration
* **JUnit**: testing for Java components

## 🌍 Language

* Code and javadoc documentation are written in **English**.
* External documentation such as project structure design chouises and tests overview as for the user manual, are written in **Italian**
> Some comments and initial drafts may contain Italian, as the project was developed in an academic setting.

## 📂 Documentation

For detailed setup, usage instructions, and examples, please refer to the **documentation** inside the `docs/` folder.

## 👥 Development Notes

This project was developed to practice:
- **Client-server architecture** design
- **Network programming with sockets**
- **Algorithm implementation (QT clustering)**
- **Multi-platform development (Desktop + Mobile)** 
- **Multithreading application programming** 


## ⚠️ Notes

This project was created for **educational purposes**.  
It is not intended for production use and may require additional optimizations, error handling improvements, and security considerations.
