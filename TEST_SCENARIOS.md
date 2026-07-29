# Test Scenarios

## 1. Client publishes a project

- Login as `client1@example.com`
- Open `Publish a project`
- Fill title, description, skills, budget, deadline
- Validate that the new project appears in the client dashboard

## 2. Developer applies to an open project

- Login as `dev1@example.com`
- Open the catalogue
- Filter by category or budget
- Open a project and submit an application
- Validate that the application appears in the developer history

## 3. Client accepts one candidate

- Login as the owning client
- Open the target project
- Accept one pending application
- Validate that:
  - the project switches to `In progress`
  - the workspace opens
  - the other pending applications are closed

## 4. Workspace collaboration

- Open the workspace as client or assigned developer
- Send a message
- Attach a file from the device
- Share the current position after granting location permission
- Validate that all three event types appear in the timeline

## 5. Review and closure

- Mark an in-progress project as finished
- Submit a client review
- Validate that the developer profile rating is updated

## 6. Admin moderation

- Login as `admin@example.com`
- Review users and projects from the admin dashboard
- Toggle the featured flag on a project
- Validate that the project becomes featured in the catalogue
