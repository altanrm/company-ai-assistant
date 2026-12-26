# Company AI Assistant

[![CI](https://github.com/altanrm/company-ai-assistant/actions/workflows/ci.yml/badge.svg)](https://github.com/altanrm/company-ai-assistant/actions/workflows/ci.yml)

A small console app that answers questions about a company's internal documents. It finds the paragraphs that match the question and sends them to Claude (Anthropic's API) together with the question, so the answer comes from the company's own rules and not from general knowledge.

The company, Orbis Market, is made up. Its documents are in `docs/`: returns and refunds, shipping and delivery, and leave and remote work.

## How it works

1. When it starts, it reads every `.txt` file in `docs/` and splits it into paragraphs.
2. For each question it counts how many words of the question appear in each paragraph and keeps the best three. Common words like "the" or "how" are ignored.
3. It sends those paragraphs and the question to the Claude API, prints the answer and shows which files were used.

Without an API key it still works, it just prints the matching paragraphs instead of an answer.

Finding the right text first and then letting the model answer from it is called retrieval-augmented generation (RAG).

## Running it

You need Java 21. Maven comes with the project (`mvnw`).

```bash
./mvnw package                              # Windows: mvnw.cmd package
java -jar target/company-ai-assistant.jar
```

With Claude:

```bash
export ANTHROPIC_API_KEY=your-key           # PowerShell: $env:ANTHROPIC_API_KEY="your-key"
java -jar target/company-ai-assistant.jar
```

It uses `claude-haiku-5-5` by default. Another model can be set with `CLAUDE_MODEL`.

## Example without an API key

```text
Loaded 19 paragraphs from the company documents.
ANTHROPIC_API_KEY is not set, so I will only show the matching paragraphs.

Question (or 'exit'): Can I work from abroad?
- Remote work: Office-based employees can work remotely up to 2 days per week, agreed with their manager. New employees work from the office for their first 3 months. Remote work from abroad is limited to 15 working days per year and needs HR approval.
- Leave and Remote Work Policy. Human Resources policy of Orbis Market (fictional). ...
- Requesting leave: Leave is requested in the HR portal at least 5 working days in advance, ...
Sources: leave-and-remote-work.txt
```

## Files

```text
src/main/java/com/altanarmagan/assistant/
├── Main.java            the question loop
├── DocumentSearch.java  loads the documents and finds matching paragraphs
├── ClaudeClient.java    calls the Claude API
└── Paragraph.java       one paragraph and the file it came from
docs/                    the company documents
src/test/                tests for the search and the API request
```

## Limitations and ideas for later

- The search only matches the same words, so "money back" doesn't find "refund". Search with embeddings would fix this.
- Questions need to be in English, like the documents.
- It doesn't remember earlier questions.

## How this was made

This is a personal project. I chose the problem it solves and decided what it should do, based on the areas I want to work in. I built it with help from Claude (Anthropic's AI assistant): we talked through the design and exchanged ideas as the project moved forward, and I got Claude's help with the code and tests wherever I needed it, which in practice was a large part of them. Every change is built and tested automatically on GitHub Actions. If something looks wrong or you have a question, feel free to open an issue.

## License

MIT, see [LICENSE](LICENSE).
