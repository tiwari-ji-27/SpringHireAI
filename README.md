# **SpringHireAI – AI-Powered ATS Resume Tracker**

## 📌 Project Overview

**SpringHireAI** is a sophisticated, enterprise-grade AI tool designed to bridge the gap between job seekers and automated Applicant Tracking Systems (ATS). By utilizing Large Language Models (LLMs) via **Spring AI**, the platform provides real-time, data-driven feedback to optimize resume performance.

* **Intelligent Resume Parsing**: Leverages **Apache Tika** to extract raw text from various file formats, including PDF and DOCX, ensuring accurate data ingestion.
* **ATS Compatibility Scoring**: Calculates a precise `matchPercentage` by comparing resume content against specific job descriptions.
* **Skill & Keyword Gap Analysis**: Identifies missing critical keywords that are essential for passing automated HR filters.
* **AI-Driven Quality Rating**: Provides a holistic resume quality score on a scale of 1-10, along with actionable improvement suggestions.
* **Structured Data Output**: Utilizes custom cleaning logic to ensure all AI-generated insights are returned in strict JSON format for seamless frontend integration.
* **Cross-Origin Enabled**: Features global CORS configuration to support secure communication with the React-based frontend hosted on Netlify.

---

## 🚀 Technology Stack

The application is built on a high-performance, AI-centric architecture designed for precision and speed:

| Technology | Detail | Purpose |
| --- | --- | --- |
| **Backend Framework** | Spring Boot 3.x | Core application orchestration and REST API development. |
| **AI Orchestration** | Spring AI (ChatClient) | Seamlessly connecting and prompting LLMs for resume analysis. |
| **Document Parser** | Apache Tika | High-fidelity text extraction from various document types (PDF/DOCX). |
| **Language** | Java 17+ | Core business logic, type safety, and robust application scaling. |
| **Build Tool** | Maven | Automating dependency management and the build lifecycle. |
| **Frontend** | React.js | Responsive UI for file uploads and dynamic report visualization. |
| **Deployment** | Netlify (Frontend) | Global hosting for the user interface. |
| **API Endpoints** | REST Controller | Managing `/analyzer` and `/ats-check` communication channels. |

## 📐 4. System Architecture & Design

**SpringHireAI** is designed around a modern AI-orchestration pipeline that transforms unstructured document data into structured career insights. The architecture follows a specialized "Parser-Prompt-Presenter" pattern to ensure high-fidelity analysis.

### 🏗️ A. Architectural Layers

* **Ingestion & Parsing Layer**: When a user uploads a resume, **Apache Tika** handles the complex task of detecting the file type and extracting the raw text stream from binary formats like PDF or DOCX.
* **Orchestration Layer (Spring AI)**: The **ResumeController** acts as the central hub. It constructs a sophisticated, context-aware prompt by merging the extracted resume text with the user-provided job description.
* **Intelligence Layer (LLM)**: The system communicates with Large Language Models via the **Spring AI ChatClient**. The model acts as an expert ATS analyzer, evaluating the text based on industry-specific criteria like match percentage and keyword density.
* **Response Sanitization Layer**: Because LLMs can sometimes return metadata or conversational text, the system includes a dedicated `cleanJson` helper method. This logic strips markdown fences (e.g., ````json`) to ensure the frontend receives a pure, valid JSON object for rendering.

<img width="1024" height="1024" alt="image" src="https://github.com/user-attachments/assets/9ccef7c9-7ec0-44c0-ae8f-b747eac6ebd7" />


### 📡 B. API Interaction Flow

| Stage | Process | Component |
| --- | --- | --- |
| **1. Request** | Multi-part file upload with a Job Description string. | `ResumeController` |
| **2. Extraction** | Parsing of PDF/DOCX into a single String. | `Apache Tika` |
| **3. Prompting** | Structuring the instructions for the AI to return specific fields like `missingKeywords`. | `ChatClient` |
| **4. Cleaning** | Removing non-JSON characters and markdown code blocks. | `cleanJson()` |
| **5. Response** | Returning a `Map<String, Object>` containing the final report. | `REST Endpoint` |

## 📁 5. Project Structure

The **SpringHireAI** project follows a standard Spring Boot directory layout, optimized for AI-driven text processing and RESTful API delivery. The separation of configuration, controllers, and resources ensures the system remains modular and easy to extend.

### 🏗️ Backend Directory Tree

Based on the provided source code and project analysis, here is the organizational structure:

```text
SpringHireAI/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/cfs/ats_checker/
│   │   │       ├── config/               # System & Network Security
│   │   │       │   ├── CorsConfig.java   # Global CORS settings
│   │   │       │   └── WebConfig.java    # MVC configurations
│   │   │       ├── controller/           # REST API Hub
│   │   │       │   └── ResumeController.java # Core AI logic & endpoints
│   │   │       └── AtsCheckerApplication.java # Main Entry Point
│   │   └── resources/
│   │       └── application.properties    # AI Model & Server keys
├── Dockerfile                            # Containerization instructions
├── mvnw                                  # Maven Wrapper
└── pom.xml                               # Dependencies (Spring AI, Tika)

```
Here is the implementation-ready configuration code for your **SpringHireAI** project, as analyzed from your project structure and `ResumeController` requirements.

---

## ⚙️ 6. System Configurations (Implementation)

### 🖥️ A. Server & File Upload (`application.properties`)

These properties manage the server environment and ensure the system can handle large resume file uploads through **Apache Tika**.

```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/api

# Multipart File Upload Configuration
# Increase limits to accommodate detailed PDF/DOCX resumes
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=15MB

# Spring AI Configuration (Example for OpenAI/Ollama)
# Ensure your API key is set in your environment variables
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-4-turbo

```

---

### 🌐 B. CORS Configuration (`CorsConfig.java`)

This configuration is critical for allowing your **Netlify** frontend (`atscheckerv1.netlify.app`) to communicate with your backend.

```java
package com.cfs.ats_checker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**") // Enable for all endpoints
                        .allowedOrigins("https://atscheckerv1.netlify.app", "http://localhost:3000")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}

```

---

### 📝 C. Logging & Web Setup (`WebConfig.java`)

Configures the internal MVC behavior and enables standard logging for request tracing.

```java
package com.cfs.ats_checker.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    // This class can be extended for custom Interceptors or View Controllers
    // It works alongside CorsConfig to manage the Web Layer
}

```
