

# SENTINEL

### Security-Aware Intelligent Dependency Injection Container

SENTINEL is a custom Java Inversion of Control (IoC) container designed to demonstrate reflection-based dependency injection, automatic dependency resolution, and non-functional requirement (NFR)-aware component selection.

The framework allows applications to define components and their requirements using custom Java annotations. SENTINEL resolves dependencies, selects suitable implementations, and manages component instances.

## 1. Project Objectives

- Design and implement a custom IoC container.
- Use Java Reflection to instantiate application components.
- Implement constructor-based dependency injection.
- Resolve direct and transitive dependencies automatically.
- Support component selection based on non-functional requirements.
- Detect missing dependencies and circular dependencies.
- Handle multiple implementations of the same interface.
- Demonstrate framework genericity through two independent applications.

## 2. Technology Stack

- Java 17
- Apache Maven
- Java Reflection API
- Custom Java Annotations
- JUnit 5
- Git and GitHub
- PlantUML

## 3. Core Architecture

SENTINEL consists of the following main components:

| Component | Responsibility |
|---|---|
| ComponentRegistry | Registers and manages available components. |
| ReflectionEngine | Creates component instances using Java Reflection. |
| SentinelContainer | Resolves dependencies and manages component creation. |
| NfrSelector | Selects implementations according to declared NFR requirements. |
| Custom Annotations | Define components, injection points, capabilities, and requirements. |

### Dependency Injection Workflow

1. Application components are registered with the component registry.
2. The client requests a component through the SENTINEL container.
3. The container examines the component's constructor.
4. Dependencies are resolved recursively.
5. NFR requirements are evaluated when multiple implementations are available.
6. The Reflection Engine instantiates the selected components.
7. The fully configured component is returned to the application.

## 4. Non-Functional Requirement Selection

SENTINEL supports component selection using declared security and performance capabilities.

Supported security levels:

- LOW
- MEDIUM
- HIGH
- CRITICAL

Supported performance levels:

- LOW
- MEDIUM
- HIGH

When a component requires a particular capability, SENTINEL evaluates available implementations and selects an eligible implementation according to its selection rules, including primary designation and component priority.

If no suitable implementation exists, or the selection is ambiguous, the container reports a configuration error.

**Note:** NFR-based selection is a component-composition mechanism. It does not replace actual application-level security controls or authorization.

## 5. Demonstration Applications

### Application 1: Secure AI Tool Gateway

Demonstrates how SENTINEL selects a suitable tool implementation for an AI agent.

- `ToolService` defines the tool interface.
- `StandardToolService` provides a standard implementation.
- `SecureToolService` declares a higher security capability.
- `AiAgent` requests a tool with HIGH security and MEDIUM performance requirements.

SENTINEL selects the suitable secure implementation.

Diagram: [Secure AI Tool Gateway](docs/diagrams/secure-ai-tool-gateway.png)

### Application 2: Intelligent Personal Data Protection System

Demonstrates NFR-based selection for processing personal information.

- `DataProcessor` defines the processing interface.
- `StandardDataProcessor` provides standard processing.
- `PrivateDataProcessor` provides a privacy-oriented processing implementation.
- `DataProtectionAgent` requests HIGH security and MEDIUM performance.

SENTINEL selects the privacy-oriented implementation, which demonstrates basic masking of personal data.

Diagram: [Personal Data Protection System](docs/diagrams/personal-data-protection.png)

**Note:** The data masking demonstration is educational and is not a complete anonymization or regulatory-compliance solution.

## 6. Project Structure

```text
SENTINEL/
├── src/
│   ├── main/
│   │   └── java/com/sentinel/
│   │       ├── annotations/
│   │       ├── container/
│   │       ├── exceptions/
│   │       ├── nfr/
│   │       └── applications/
│   │           ├── gateway/
│   │           └── dataprotection/
│   └── test/
│       └── java/com/sentinel/
├── docs/
│   └── diagrams/
│       ├── secure-ai-tool-gateway.puml
│       ├── secure-ai-tool-gateway.png
│       ├── personal-data-protection.puml
│       └── personal-data-protection.png
├── pom.xml
├── .gitignore
└── README.md
```

## 7. Build and Test

Make sure Java and Maven are installed.

Run the following command from the project root:

```bash
mvn clean test
```

This command cleans the previous build, compiles the project, and executes the JUnit test suite.

## 8. Running the Demonstration Applications

The two demonstration applications can be executed independently.

Main classes:

- `com.sentinel.applications.gateway.config.GatewayApplication`
- `com.sentinel.applications.dataprotection.config.DataProtectionApplication`

Open the respective main class in IntelliJ IDEA and run it.

## 9. Testing

The project includes unit and integration tests covering:

- Component registration.
- Reflection-based instantiation.
- Constructor injection.
- Dependency resolution.
- Missing dependency detection.
- Circular dependency detection.
- NFR-based component selection.
- Application integration.

## 10. Future Improvements

Potential improvements include:

- Package scanning and automatic component discovery.
- External configuration support.
- More advanced NFR selection strategies.
- Enhanced lifecycle management.
- Additional security and performance evaluation.
- More demonstration applications.

## 11. Academic Context

Developed as an academic project for the Component-Based Software Engineering course.

The project demonstrates the design and implementation of a custom Inversion of Control container and Dependency Injection framework using Java Reflection, custom annotations, and non-functional requirement-based component selection.

