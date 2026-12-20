# Evals and the model string

## Model string

To move API code to Astra 6.3, run `$openai-docs migrate this project to gpt-6.3-astra` in Codex (from OpenAI's 6.3 guide). Review the diff. Don't just swap the model name.

## Evals

OpenAI: "we advise leaning on robust evals in your application to test the performance of new models". Pick 3 to 5 real tasks, run them before and after the edit with the same reasoning settings, and compare.
