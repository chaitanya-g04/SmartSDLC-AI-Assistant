
# SmartSDLC - AI-Powered Development Assistant

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen)
![React](https://img.shields.io/badge/React-Vite-blue)
![Ollama](https://img.shields.io/badge/AI-Ollama-black)

SmartSDLC is a full-stack AI assistant that helps developers generate code, understand requirements, and improve software development productivity.

The application combines a Java Spring Boot REST API, a React interface, and a locally hosted Ollama model to provide a private, configurable AI-assisted development workflow.

---

## 1. What This Project Does

SmartSDLC is a web application that uses AI to assist developers throughout the software development process.

The application provides an interface where users can submit prompts and generate code using an AI model.

### Key Features

- AI-powered code generation
- User-friendly dashboard
- React-based frontend
- Java Spring Boot backend
- REST API communication
- Local AI integration using Ollama
- Project structure designed for future enhancements

---

## 2. Application Screenshots

### Dashboard

![SmartSDLC Dashboard](docs/Screenshots/Dashboard.png.png)

### AI Code Generation

![AI Code Generation](docs/Screenshots/Code_Generation.png.png)

---

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| React.js | Frontend development |
| Vite | Frontend build tool |
| JavaScript | Frontend functionality |
| HTML and CSS | User interface |
| Maven | Backend dependency management |
| Ollama | Local AI model integration |
| H2 Database | Local database |
| Git | Version control |
| GitHub | Source code management |

---

## 4. Project Structure

```text
SmartSDLC-AI-Assistant/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   └── vite.config.js
│
├── docs/
│   └── Screenshots/
│       ├── Dashboard.png.png
│       └── Code_Generation.png.png
│
└── README.md
```

*The folder structure above is a simplified overview. Actual folders may differ depending on the project version.*

---

## 5. Requirements

Install the following software before running the application:

- Java JDK 21 or later
- Apache Maven
- Node.js and npm
- Ollama
- Git

Check the installations:

```bash
java -version
mvn -version
node -v
npm -v
git --version
ollama --version
```

---

## 6. How to Run the Project

### Step 1: Clone the Repository

```bash
git clone https://github.com/chaitanya-g04/SmartSDLC-AI-Assistant.git
```

Navigate into the project folder:

```bash
cd SmartSDLC-AI-Assistant
```

### Step 2: Start the Backend

Open a terminal in the backend project directory.

Run:

```bash
mvn spring-boot:run
```

The Spring Boot backend runs at:

```text
http://localhost:8080
```

### Step 3: Start the Frontend

Open another terminal in the frontend directory.

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Open the frontend in your browser:

```text
http://localhost:5173
```

### Step 4: Start Ollama

Make sure Ollama is installed and running.

Check available models:

```bash
ollama list
```

If your configured model is not downloaded, download the model specified in your application configuration.

For example:

```bash
ollama pull llama3.2
```

Make sure the model name in the application configuration matches the model installed in Ollama.

---

## 7. Application Workflow

1. Start the Ollama service.
2. Run the Spring Boot backend.
3. Start the React frontend.
4. Open the application in a browser.
5. Enter a prompt describing the code you want to generate.
6. Submit the prompt.
7. The frontend communicates with the backend through REST APIs.
8. The backend processes the request and communicates with the configured AI model.
9. The generated response is returned and displayed in the application.

---

## 8. Backend and API

The backend is developed using Java and Spring Boot.

It is responsible for:

- Handling HTTP requests
- Exposing REST API endpoints
- Processing user prompts
- Communicating with the AI service
- Returning responses to the frontend

The frontend and backend communicate through HTTP-based REST APIs.

---

## 9. Database

The application is configured to use an H2 database for local development.

H2 is an in-memory or file-based relational database that can be used without installing a separate database server.

Database configuration is maintained in the Spring Boot application configuration file.

---

## 10. Testing and Build

To build the backend:

```bash
mvn clean package
```

To run backend tests:

```bash
mvn test
```

To install frontend dependencies:

```bash
npm install
```

To build the frontend:

```bash
npm run build
```

---

## 11. Troubleshooting

### Backend does not start

- Verify Java installation.
- Verify Maven installation.
- Check whether port 8080 is already in use.
- Review the backend terminal for error messages.

### Frontend does not start

- Verify Node.js and npm installation.
- Run `npm install`.
- Check whether port 5173 is already in use.

### AI generation does not work

- Verify Ollama is installed and running.
- Run `ollama list` to check installed models.
- Confirm that the configured model name is correct.
- Check backend logs for connection errors.

---

## 12. Future Enhancements

- User authentication and authorization
- Support for multiple AI models
- Improved requirement analysis
- Automated code testing
- Code quality analysis
- Software documentation generation
- Deployment automation
- Integration with additional development tools

---

## 13. Author

**SmartSDLC – AI-Powered Code Assistant**

Developed and enhanced as a software development project using Java, Spring Boot, React, and local AI integration.

---

## 14. License

This project is intended for educational and learning purposes.
