# Instructions for Codex

- This is my EECS3311 Java 21 meal planner (JavaFX GUI + CLI + Agent.jar). Build with Maven.
- The KUMA evaluation template is in kuma/. Do not change kuma/evaluate.py, kuma/java_session.py or kuma/preflight.py.
- Never open, print or copy the .env file. Never print, store, commit or ask for API keys. Keys come only from the ANTHROPIC_API_KEY and KUMA_API_KEY environment variables.
- Never put keys in code, Dockerfile, requirement.md, README, tests or results.
- Explain your plan before editing. Keep changes small and focused. Show me the diff.
- Do not delete or rewrite existing features. Do not run git commit or git push; I commit myself.
- Tests must not call the real Claude API (use a fake LLMClient).
