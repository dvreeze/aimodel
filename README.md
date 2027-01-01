# Simple AI Model Application

## Introduction and requirements

A simple Spring Boot web application, exposing an LLM running in an Ollama Docker container.

This is simply an attempt to learn from the
[Spring AI Workshop](https://github.com/danvega/spring-ai-workshop/blob/main/slides/ai-java-developers-full-course.pdf)
given by Dan Vega, and to put this into practice.

This web application requires a running [Ollama Docker container](https://hub.docker.com/r/ollama/ollama) in order to run.
See [Ollama quickstart](https://docs.ollama.com/quickstart) for more information about running Ollama. For example:

```bash
docker run -d -v ollama:/root/.ollama -p 11434:11434 --name ollama ollama/ollama

# Executing commands directly in this container, using the Llama3 LLM:
docker exec -it ollama ollama run llama3
# Or, using another model (see e.g. https://lumadock.com/tutorials/best-ollama-models)
docker exec -it ollama ollama run llama3.2:3b
```

For more information on using an Ollama Docker container from Spring AI, see
[Spring AI and Ollama](https://docs.spring.io/spring-ai/reference/integrations/models/ollama/index.html).

For more on Spring AI, see
[Spring AI reference documentation](https://docs.spring.io/spring-ai/reference/index.html).

## Sample requests

Sample HTTP request:

```bash
#!/bin/bash
PROMPT="Is+the+Foreign+Function+and+Memory+Java+API+a+game+changer"

curl http://localhost:8080/ollama/prompt?message=${PROMPT} | jq
```

That was an interesting one. The same prompt but using the shorthand FFM led to a reply that had
nothing to do with the Foreign Function and Memory API in Java.

Another request, limiting the topic to programming languages:

```bash
#!/bin/bash
PROMPT="Is+the+Foreign+Function+and+Memory+Java+API+a+game+changer"

curl http://localhost:8080/ollama/pl/prompt?message=${PROMPT} | jq
```

When changing the prompt to one about an entirely different topic, the LLM will let us know.
