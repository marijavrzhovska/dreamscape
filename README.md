# DreamScape

DreamScape is a comprehensive flight booking and management system specifically designed for the United States domestic travel market. The application provides an end-to-end solution for travelers, allowing them to search for flights, manage accommodations, and handle transportation logistics through a centralized digital platform.
#### Core Functionality

    Real-time Aviation Data: The platform integrates the AirLabs API to fetch accurate, up-to-date information regarding flight schedules, airline details, and airport coordinates across the United States.

    Unified Booking Management: Users can organize their entire itinerary, including flights, hotel stays, and taxi services, within a single interface.

    AI-Powered Assistance: A dedicated travel assistant is integrated into the application, powered by the Groq large language model, to facilitate natural language interactions and provide instant user support.

    Automated Documentation: Upon successful transaction, the system generates a formal PDF receipt, ensuring users have immediate access to their booking confirmation.

#### Technical Architecture

The system is built upon a modern technological stack designed for scalability and performance:

    Frontend: Developed using Flutter, the application delivers a responsive and high-performance user experience across Web, Android, and iOS platforms.

    Backend: The server-side logic is implemented with Java and the Spring Boot framework, providing a robust environment for managing RESTful services and business logic.

    Database: PostgreSQL is utilized as the primary relational database management system, handling complex data relationships for users, flights, and bookings with high reliability.

    API Integration:

        AirLabs API: Utilized for global aviation data and real-time flight tracking.

        Groq API: Leveraged for advanced AI capabilities and intelligent chat responses.

    Testing and Documentation: Swagger (OpenAPI) is integrated into the backend to provide a standardized interface for API documentation and endpoint testing.
