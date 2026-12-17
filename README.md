# SmartSDLC – AI-Powered Code Assistant

A Java full-stack rebuild of the SmartSDLC internship chatbot. The project contains a Spring Boot REST API, a React web interface, conversation history, and an optional AI-provider connection. It replaces the original Streamlit interface with React and the FastAPI backend with Java/Spring Boot.

> **Read this file before running the application.** It contains the project overview, requirements, setup instructions, run commands, configuration, API details, testing steps, troubleshooting, security notes, and GitHub upload instructions.

---

## 1. What this project does
## Application Screenshots

### Dashboard
![SmartSDLC Dashboard](docs/screenshots/Dashboard.png)

### AI Code Generation
![AI Code Generation](docs/screenshots/Code_Generation.png)

SmartSDLC is a web application for common programming-assistant tasks. A user selects a task, chooses a programming language, enters a requirement and/or source code, and submits it to the Java backend.

### Included task modes

| Task | What it is for | Required user input |
|---|---|---|
| Generate | Create a code example from a written requirement | Requirement/prompt |
| Debug | Inspect submitted code and identify likely issues | Source code |
| Correct | Suggest a corrected version of submitted code | Source code |
| Explain | Explain submitted code | Source code |
| Tests | Suggest test cases for submitted code | Source code |
| Complexity | Discuss likely time and space complexity | Source code |

The application also provides:

- A React chat interface with task and language selectors.
- Saved conversation history.
- Ability to reopen and delete conversations.
- Java backend validation and centralized API error responses.
- A local H2 file database by default.
- An optional MySQL database profile.
- A built-in **Demo** assistant so the project can be launched without an AI key.
- An optional OpenAI-compatible chat-completions provider adapter.

### Important: Demo mode and real AI mode

The default `demo` mode is a built-in demonstration implementation. It uses deterministic sample logic and simple checks; it is **not a real generative-AI model** and should not be represented as one.

To get real model-generated responses, configure a compatible AI provider using the environment variables in [Section 7](#7-connect-a-real-ai-provider-optional). The provider adapter currently uses the OpenAI-compatible Chat Completions HTTP format. A provider with a different API format needs its own adapter.

The original Google Colab notebook was not included with this project. Therefore, its exact provider, prompts, and Python implementation have not yet been migrated. The project implements the described application capabilities in a new Java/React structure.

---

## 2. Technology stack

| Part | Technology | Purpose |
|---|---|---|
| Backend language | Java 21 | Application logic |
| Backend framework | Spring Boot 4.2.0 | REST API and application configuration |
| Web layer | Spring MVC | HTTP endpoints |
| Persistence | Spring Data JPA | Database access |
| Default database | H2 file database | Local development without installing a database server |
| Optional database | MySQL 8 | Persistent SQL database server |
| Frontend | React 19 + Vite 8 | Chatbot web interface |
| Frontend language | JavaScript (ES modules) | Browser-side application behavior |
| Build | Maven and npm | Build and dependency management |
| Tests | JUnit 5 / Spring Boot Test | Backend automated tests |
| CI | GitHub Actions | Backend test and frontend build checks |

---

## 3. Requirements

Install the following before running the project:

1. **JDK 21** – required to compile and run the backend.
2. **Maven 3.9 or later** – used to download Java dependencies, run the backend, and execute tests. The commands below use `mvn`.
3. **Node.js 22.12 or later** – required by the Vite 8 frontend. Install the current compatible Node.js LTS release.
4. **npm** – installed with Node.js.
5. **Visual Studio Code** – recommended editor.

MySQL and an AI API key are not required to run the default demo setup. An internet connection is required on the first run so Maven and npm can download project dependencies.

### Check the installations

Open a VS Code terminal and run:

```powershell
java -version
mvn -version
node -v
npm -v
```

Confirm that Java reports version 21 and that Node.js meets the Vite requirement. If a command is not recognized, install the missing tool and restart VS Code so its terminal refreshes the PATH.

### Recommended VS Code extensions

- Extension Pack for Java
- Spring Boot Extension Pack
- Prettier - Code formatter

Extensions are recommended for editor support; they are not needed to run the application from the terminal.

---

## 4. Folder and file structure

The ZIP contains one top-level folder named `SmartSDLC-AI-Assistant`. Open that folder (not just the ZIP file) in VS Code.

```text
SmartSDLC-AI-Assistant/
├── README.md                         # This complete project guide
├── LICENSE                           # MIT license
├── .gitignore                        # Excludes build output, secrets, and local data
├── RUN-WINDOWS.ps1                   # Prints the two Windows run commands
├── .vscode/
│   └── extensions.json               # Recommended VS Code extensions
├── .github/
│   └── workflows/
│       └── ci.yml                    # GitHub Actions backend/frontend checks
├── backend/
│   ├── pom.xml                       # Maven project and Java dependencies
│   ├── .env.example                  # Example backend configuration names
│   ├── data/                         # H2 file database is created here at runtime
│   └── src/
│       ├── main/
│       │   ├── java/com/smartsdlc/
│       │   │   ├── ai/               # Assistant provider interface and implementations
│       │   │   ├── config/           # Web/CORS configuration
│       │   │   ├── controller/       # REST API endpoints
│       │   │   ├── dto/              # API request and response objects
│       │   │   ├── entity/           # JPA database entities
│       │   │   ├── exception/        # API exception handling
│       │   │   ├── model/            # Enums and application models
│       │   │   ├── repository/       # Spring Data repositories
│       │   │   ├── service/          # Application workflow/business logic
│       │   │   └── SmartSdlcApplication.java
│       │   └── resources/
│       │       ├── application.yml   # Default H2/demo configuration
│       │       ├── application-mysql.yml
│       │       └── create-database-mysql.sql
│       └── test/java/com/smartsdlc/  # Backend tests
└── frontend/
    ├── package.json                 # React/Vite dependencies and commands
    ├── .env.example                 # Frontend configuration example
    ├── index.html
    ├── vite.config.js                # Dev server and API proxy
    └── src/
        ├── api/                      # HTTP calls to the backend
        ├── components/               # Sidebar and message components
        ├── App.jsx                   # Main application screen and behavior
        ├── main.jsx                  # React entry point
        └── styles.css                # Application styles
```

---

## 5. Run the project in VS Code on Windows

### Step 1 – Extract and open the project

1. Extract `SmartSDLC-AI-Assistant.zip` to a normal folder, for example `C:\Projects\`.
2. Open VS Code.
3. Select **File → Open Folder**.
4. Select the extracted `SmartSDLC-AI-Assistant` folder.
5. Open **Terminal → New Terminal**.

The terminal should be at the project root, where `README.md`, `backend`, and `frontend` are visible.

### Step 2 – Start the Java backend

Open the first VS Code terminal and run:

```powershell
cd backend
mvn spring-boot:run
```

The first run may take a few minutes while Maven downloads dependencies. Wait for Spring Boot's startup-complete message. Keep this terminal open while using the application.

The backend runs at:

- API base URL: `http://localhost:8080/api/v1`
- Health check: `http://localhost:8080/api/v1/health`
- H2 database console: `http://localhost:8080/h2-console`

The default AI mode is `demo` and the default database is the local H2 file database.

### Step 3 – Start the React frontend

Open a **second** VS Code terminal. From the project root, run:

```powershell
cd frontend
npm install
npm run dev
```

Keep this terminal open as well. Vite prints a local development URL. Normally it is:

```text
http://localhost:5173
```

Open that URL in your browser. The React development server proxies `/api` requests to `http://localhost:8080`.

### Step 4 – Try the application

1. Select one of the task tabs: Generate, Debug, Correct, Explain, Tests, or Complexity.
2. Select a programming language.
3. For **Generate**, enter a written requirement. Example: `Write a Java Bubble Sort program with comments.`
4. For other tasks, paste source code into the code area. You may also add an instruction in the prompt box.
5. Click **Run assistant**.
6. The conversation and messages are stored in the local database and shown in the history sidebar.

### Start-up summary

Keep two terminals running:

| Terminal | Commands | Address |
|---|---|---|
| 1 – Backend | `cd backend` then `mvn spring-boot:run` | `http://localhost:8080` |
| 2 – Frontend | `cd frontend` then `npm install` and `npm run dev` | `http://localhost:5173` |

If either server stops, restart its command in that terminal.

---

## 6. Run on macOS or Linux

Open a terminal at the extracted project root.

**Terminal 1 – Backend:**

```bash
cd backend
mvn spring-boot:run
```

**Terminal 2 – Frontend:**

```bash
cd frontend
npm install
npm run dev
```

Open the local URL shown by Vite, normally `http://localhost:5173`.

---

## 7. Connect a real AI provider (optional)

The application starts in demo mode. To use an actual model, configure the backend's OpenAI-compatible provider before starting Spring Boot.

The backend reads these environment variables:

| Variable | Meaning | Example |
|---|---|---|
| `AI_MODE` | Provider selection | `openai-compatible` |
| `AI_BASE_URL` | Provider's API base URL | `https://provider.example/v1` |
| `AI_MODEL` | Model name expected by the provider | Provider-specific model ID |
| `AI_API_KEY` | API key, when required by the provider | Keep private; never commit it |

### Windows PowerShell example

Replace the example URL, model name, and key with values from the provider you actually use:

```powershell
$env:AI_MODE = "openai-compatible"
$env:AI_BASE_URL = "https://YOUR-PROVIDER-ENDPOINT/v1"
$env:AI_MODEL = "YOUR_MODEL_NAME"
$env:AI_API_KEY = "YOUR_API_KEY"

cd backend
mvn spring-boot:run
```

### macOS/Linux example

```bash
export AI_MODE="openai-compatible"
export AI_BASE_URL="https://YOUR-PROVIDER-ENDPOINT/v1"
export AI_MODEL="YOUR_MODEL_NAME"
export AI_API_KEY="YOUR_API_KEY"

cd backend
mvn spring-boot:run
```

The adapter expects an endpoint compatible with the OpenAI Chat Completions request/response format. Some local or hosted services provide this format. For example, a local Ollama server commonly exposes an OpenAI-compatible base URL such as `http://localhost:11434/v1`; the Ollama service must be installed, running, and have the selected model downloaded first.

If your provider uses a different API format, this adapter will not work unchanged. The provider must be identified and a provider-specific implementation added to the backend's `AssistantProvider` abstraction.

**Protect credentials:**

- Never paste an API key into React code or commit it to GitHub.
- Do not put a real key in `.env.example`, README examples, screenshots, or source files.
- Use environment variables in the backend terminal as shown above.
- If a key is accidentally published, revoke it with the provider and create a replacement.

---

## 8. Use MySQL instead of the default H2 database (optional)

The project uses H2 by default, so MySQL is not needed for the first run. To use MySQL, make sure MySQL Server is installed and running.

### Step 1 – Create the database

Connect to MySQL and run:

```sql
CREATE DATABASE smartsdlc
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### Step 2 – Set the database environment variables

Windows PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "mysql"
$env:DB_URL = "jdbc:mysql://localhost:3306/smartsdlc?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```

macOS/Linux:

```bash
export SPRING_PROFILES_ACTIVE="mysql"
export DB_URL="jdbc:mysql://localhost:3306/smartsdlc?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="YOUR_MYSQL_PASSWORD"
```

### Step 3 – Start the backend

```bash
cd backend
mvn spring-boot:run
```

The `mysql` Spring profile selects `application-mysql.yml`. JPA is configured to update the schema for local development. Before production use, introduce versioned schema migrations (for example, Flyway), review database permissions, and change the schema-management strategy.

---

## 9. API reference

All API endpoints are served by the Spring Boot backend on port `8080`.

| HTTP method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/health` | Returns application status and selected assistant mode |
| POST | `/api/v1/chat` | Sends a task to the assistant and stores both messages |
| GET | `/api/v1/conversations` | Lists saved conversations |
| GET | `/api/v1/conversations/{id}/messages` | Returns messages for a conversation |
| DELETE | `/api/v1/conversations/{id}` | Deletes a conversation and its messages |

### Example chat request

Send a `POST` request to `http://localhost:8080/api/v1/chat` with `Content-Type: application/json`:

```json
{
  "conversationId": null,
  "taskType": "GENERATE",
  "language": "Java",
  "prompt": "Write a Bubble Sort program with comments.",
  "code": ""
}
```

For a follow-up message, send the returned `conversationId` to continue the same conversation.

Allowed `taskType` values:

- `GENERATE`
- `DEBUG`
- `CORRECT`
- `EXPLAIN`
- `TESTS`
- `COMPLEXITY`

For tasks other than `GENERATE`, provide source code in the `code` property.

---

## 10. Database and conversation behavior

The default H2 database is file-backed, not an in-memory database. Conversation data is saved under `backend/data/` and normally remains after the backend stops and starts again.

The application stores:

- Conversation ID and title.
- Message ID and conversation relationship.
- Message role (`USER` or `ASSISTANT`).
- Task type and programming language.
- Message text and timestamp.

When sending a follow-up turn, the backend includes recent saved messages as context for the selected assistant provider. The current service limits this context to the most recent eight messages and caps the context text length.

The H2 console is available only in the default development configuration:

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/smartsdlc`
- Username: `sa`
- Password: leave blank

Do not expose the H2 console publicly or enable it in a production deployment.

---

## 11. Run tests and build the project

Run these commands from the project root.

### Backend tests

```powershell
cd backend
mvn test
```

On macOS/Linux, use the same command in a terminal.

### Build the frontend for production

Open another terminal:

```powershell
cd frontend
npm install
npm run build
```

The compiled frontend files are written to `frontend/dist/`.

### Build the backend JAR

```powershell
cd backend
mvn clean package
```

The JAR is created in `backend/target/`.

### GitHub Actions

The repository includes `.github/workflows/ci.yml`. After pushing to GitHub, the workflow attempts to:

- Set up Java 21 and run `mvn test`.
- Set up Node.js 22, install frontend dependencies, and run `npm run build`.

Check the **Actions** tab in your GitHub repository to see whether those jobs pass.

### Verification status of this ZIP

The project files and configuration were inspected during packaging. The Maven POM was parsed as XML and the frontend package manifest was parsed as JSON. The built-in demo assistant was smoke-tested with a JDK 21 compile/run harness; its sample Bubble Sort generation and basic code-check paths were exercised.

A complete Maven dependency-resolving build and Vite production build were **not** run in the packaging environment because Maven was not installed there and external dependency downloads were unavailable. Run the commands above on your computer or use the included GitHub Actions workflow to complete those checks. Do not describe the application as fully build-verified until those checks pass.

---

## 12. Troubleshooting

### `java` or `mvn` is not recognized

Install JDK 21 and Maven, configure their `bin` folders in Windows PATH, then close and reopen VS Code. Run `java -version` and `mvn -version` again.

### `node` or `npm` is not recognized

Install a compatible Node.js release and reopen VS Code. Run `node -v` and `npm -v` again.

### Port 8080 is already in use

Stop the other process using port 8080, or change `server.port` in `backend/src/main/resources/application.yml` and update the Vite proxy target in `frontend/vite.config.js` to match.

### Port 5173 is already in use

Stop the other frontend process or configure another Vite port in `frontend/vite.config.js`.

### Frontend says the API is unavailable

Confirm that the backend terminal shows that Spring Boot started successfully. Open `http://localhost:8080/api/v1/health` in a browser. Keep the backend running while using the React page.

### Maven cannot download dependencies

Check your internet connection and retry `mvn spring-boot:run` or `mvn test`. If you are behind a company or college proxy, configure Maven's proxy settings.

### npm install fails

Check that your Node.js version meets the Vite requirement, verify internet access, and retry `npm install` from the `frontend` folder.

### Real AI request fails

Check the provider's base URL, model name, API key, account access, and whether the endpoint supports the OpenAI-compatible Chat Completions format. The application should still start in `demo` mode without those settings.

### MySQL connection fails

Check that MySQL Server is running, the database exists, the username and password are correct, and `SPRING_PROFILES_ACTIVE=mysql` is set in the same terminal where Spring Boot is launched.

---

## 13. Security and known limitations

- This is a local development/portfolio project, not a production-ready multi-user service.
- User registration, login, roles, JWT authentication, and multi-user authorization are not implemented.
- The demo assistant is not an LLM. Real model output requires a supported provider configuration.
- The original Colab notebook was not provided, so exact prompt and model parity with the internship version remains to be verified.
- The application does not execute submitted code. Do not execute untrusted code directly on the application server. A code-execution feature would need a properly isolated sandbox with CPU, memory, time, filesystem, and network restrictions.
- Validate generated code before using it in real systems. AI output can be incorrect or unsafe.
- H2 console and `ddl-auto: update` are development conveniences, not recommended production defaults.
- Do not commit API keys, passwords, private notebooks, generated database files, or personal chat history.

---

## 14. Upload the project to GitHub

Create an empty repository on GitHub first. Do not add a README or license through GitHub if you already have them in this project folder.

Open a terminal in the `SmartSDLC-AI-Assistant` root folder (the folder containing this README) and run:

```powershell
git init
git add .
git status
git commit -m "Initial SmartSDLC Java full-stack project"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/SmartSDLC-AI-Assistant.git
git push -u origin main
```

Replace `YOUR-USERNAME` with your GitHub username and use the URL of your own repository. Review `git status` before committing to ensure that no secrets or private data are included.

After pushing, open the repository's **Actions** tab and review the CI workflow results. Also add a short project description and screenshots after you have run the app locally.

---

## 15. Suggested next improvements

After the baseline project runs and its tests pass, possible next development tasks are:

1. Review the original Colab notebook and migrate its exact prompts/provider integration.
2. Add user registration and authentication.
3. Add a code editor with syntax highlighting.
4. Add provider-specific AI adapters and response streaming.
5. Add integration tests for the REST API and persistence layer.
6. Add an isolated code-execution sandbox if execution is required.
7. Deploy the frontend, backend, and database using production configuration and secret management.

---

## License

This project is distributed under the MIT License. See [LICENSE](LICENSE).
