# Mindful Minute – Java Web App

Mindful Minute is a pastel-themed wellness companion that collects daily moods, sends the data to a Java servlet, and responds with advice, quotes, and a wellness score. The UI is pure HTML/CSS/JS, while the backend is a single beginner-friendly servlet.

## Project Structure
```
frontend/
  index.html      # Responsive UI + form + results card
  styles.css      # Pastel theme, animations, layout
  app.js          # Fetch logic + localStorage streak tracking
backend/
  src/
    MindfulMinuteServlet.java  # Core advice/score engine
  WEB-INF/
    web.xml                   # Servlet mapping
README.md
```

## How It Works
1. The user submits their mood, energy, stress, sleep, and completion status.
2. `app.js` sends a JSON POST request to `/analyze`.
3. `MindfulMinuteServlet` calculates micro-advice, pulls a quote, scores the check-in, and replies with JSON.
4. The frontend renders the response, updates the streak counter, and stores the last seven scores in `localStorage`.

## Running the Backend Locally
1. Install a servlet container such as Apache Tomcat (9+).
2. Copy the `backend` folder contents into a standard Java web project (e.g., place `MindfulMinuteServlet.java` inside `src` and keep `WEB-INF/web.xml`).
3. Compile the servlet (most IDEs/containers handle this automatically) and deploy the WAR to Tomcat so that `/analyze` is reachable.
4. Ensure the server runs at `http://localhost:8080/your-app-name` (or update the fetch URL in `app.js`).

### Quick Tomcat Steps
- Place the project under `<tomcat>/webapps/mindful-minute`.
- Compile with `javac -cp <tomcat>/lib/servlet-api.jar -d WEB-INF/classes src/MindfulMinuteServlet.java`.
- Start Tomcat and visit `http://localhost:8080/mindful-minute/frontend/index.html` (adjust paths as needed).

## Running the Frontend
- Open `frontend/index.html` directly in a modern browser for static testing, or host it with a simple HTTP server (e.g., `npx serve frontend`).
- Make sure the fetch URL matches where the servlet is deployed (default `/analyze` assumes same origin). If serving frontend separately, change the fetch call to the full backend URL.

## Deployment Tips
1. **Render.com** (free tier)
   - Deploy the servlet using a Dockerfile or Maven/Tomcat buildpack.
   - Serve the static `frontend` via Render Static Site, pointing `app.js` fetch to the Render backend URL.
2. **Other free Java hosts**
   - Any host that supports Servlet 4.0 (e.g., Railway, Fly.io) works as long as `/analyze` is exposed over HTTPS.

## Customization Ideas
- Expand the quote bank by mood.
- Add charts (e.g., Canvas API) for score trends.
- Store streaks on the server so they roam with the user.

Enjoy mindful coding!
