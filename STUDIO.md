# Studio deployment

Deploy with the matching frontend branch. The /api/signal WebSocket now takes the JWT as its first text frame. Route both REST and WebSocket traffic to the same instance. The signaling registry is in memory and supports one active socket per account.

Use Java 17 and Maven. Set SPRING_DATA_MONGODB_URI with a database name, JWT_SECRET with a Base64 signing key, and APP_CORS_ALLOWED_ORIGIN_PATTERNS for the trusted frontend origins. Use the prod Spring profile for production. Never commit environment files. Run mvn test and mvn spring-boot:run.

Set GEMINI_API_KEY on the backend only. Spring AI targets the Google Gemini compatibility API with gemini-3.1-flash-lite and gemini-embedding-2. Use a free-tier project if required. Availability and quotas depend on the project. Verify Google data terms before sending any educational records. Without a key the AI endpoints return 503. No OpenAI credential is needed.

MongoDB stores study_notes and direct_messages. Confirm the runtime account can create indexes. Existing assignment repair is disabled unless app.repair-assignments=true. That switch rewrites references and automatically assigns students, so take a backup before deliberately using it. No repair is required for this release.

Acceptance checks with disposable data

- Assign one student to a mentor. Publish a Markdown note, ask about a fact, then withdraw it. Confirm another mentor’s student cannot access it.
- Send a message, reconnect and verify ordering and unread counts. Check that reassignment blocks access to the old conversation.
- Start a meeting in two separate browser profiles. Check both directions, decline, offline handling and hangup. In a group the mentor is the hub and owns the end time.
- Assign tasks to two students, update one status and check that the other student’s status is unchanged. Check individual feedback and attendance.
- Review transcript drafts and ranked suggestions before acting on them. Matching never changes assignments.
