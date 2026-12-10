# NEBULA — Duelo espacial

Jogo de combate espacial local em tempo real, feito em Java 26 com JavaFX.

## Requisitos

- JDK 26 ou superior
- Maven instalado

## Como executar

No terminal, na pasta do projeto, inicie com Maven:

```bash
mvn javafx:run
```

No IntelliJ IDEA, recarregue o projeto Maven e execute `org.example.Main`.

## Controles

- **WASD** ou **setas**: mover a nave
- **Espaço**: disparar
- **P** ou **Esc**: pausar e retomar
- **Enter**: iniciar no menu, retomar pausado ou começar outra partida após o fim
- **F1** no menu: abrir os controles

## Telas

- Menu inicial com início de partida e ajuda dos controles
- Partida em tempo real contra o computador
- Pausa que conserva o progresso
- Resultado de vitória ou derrota, com opções para jogar novamente ou voltar ao menu

O jogo roda localmente; não há conexão online implementada.
Os fundos pixel art ficam em `src/main/resources/org/example/ui` e são carregados pelo JavaFX durante a execução.

## Todo

-retirar maquina de teste
-configurar servidor local
-adicionar assets
-?fazer testes?
-adicionar mais interfaces e revisar o codigo
-colocar um linter ou semelhante


