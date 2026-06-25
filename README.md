# Monitor de Pasta Promob (Troca-Arquivo-Pasta-Promob)

Este projeto é um utilitário desenvolvido em **Java** para monitorar em tempo real uma pasta de origem (onde o Promob gera ou atualiza arquivos de clientes) e mover automaticamente esses arquivos para uma pasta de destino configurada (por exemplo, na Área de Trabalho ou em rede).

O monitoramento roda silenciosamente em segundo plano (background) no Windows e inicia de forma automática junto com o sistema operacional.

---

## 🚀 Funcionalidades

- **Monitoramento em Tempo Real:** Utiliza a API `WatchService` do Java para capturar o momento exato em que novos arquivos são criados.
- **Tratamento de Arquivos Bloqueados:** Inclui uma lógica de retentativa inteligente (5 tentativas com intervalo de 1 segundo). Se o arquivo ainda estiver sendo gravado pelo Promob (download/cópia em andamento), o programa aguarda até que ele seja liberado antes de movê-lo, evitando corrupção de dados.
- **Execução Silenciosa:** O programa roda em segundo plano através de um script VBScript (`iniciar_silencioso.vbs`), sem exibir janelas pretas de terminal.
- **Instalador Automatizado:** Script `.bat` que compila o código, cria as pastas necessárias e configura a inicialização automática com o Windows.
- **Desinstalador Prático:** Script `.bat` para encerrar o serviço em execução e removê-lo da inicialização do Windows de forma limpa.

---

## 📁 Estrutura do Projeto

- `main.java`: Código-fonte principal em Java contendo a lógica de monitoramento (`WatchService`) e movimentação de arquivos.
- `main.class`: Arquivo compilado resultante do código-fonte.
- `iniciar_silencioso.vbs`: Script que inicia a aplicação Java usando `javaw` de forma oculta (sem console visível).
- `instalar.bat`: Script em lote para compilar o código, configurar o atalho de inicialização no Windows e iniciar o serviço.
- `desinstalar.bat`: Script em lote para parar o processo em segundo plano e remover a inicialização automática do Windows.

---

## ⚙️ Pré-requisitos

Para rodar este utilitário, você precisa do **Java JDK** instalado e configurado nas variáveis de ambiente do seu sistema (o comando `javac` e `java`/`javaw` devem estar acessíveis pelo terminal).

---

## 🔧 Configuração e Personalização

Antes de instalar, você pode alterar os caminhos das pastas de origem e destino diretamente no arquivo `main.java`.

1. Abra o arquivo [main.java](file:///c:/Users/Ralf/Desktop/Programação/Troca-Arquivo-Pasta-Promob/main.java) em um editor de texto.
2. Localize as linhas **8** e **11** e altere os caminhos:

```java
// Caminho da pasta monitorada (onde os arquivos aparecem)
String caminhoOrigem = "C:\\ProgramData\\Procad\\Promob Studio Bartz\\Clientes";

// Caminho de destino (para onde os arquivos serão movidos)
String caminhoDestino = "C:\\Users\\Ralf\\Desktop\\destino";
```

> [!IMPORTANT]
> Lembre-se de duplicar as barras invertidas (`\\`) nos caminhos do Windows no código Java.

---

## 📥 Instalação

1. Configure as pastas no arquivo `main.java` como descrito acima.
2. Dê um duplo clique no arquivo `instalar.bat`.
3. O script irá:
   - Verificar a presença do Java.
   - Compilar o arquivo `main.java` gerando o `main.class`.
   - Garantir que a pasta de destino exista.
   - Criar um atalho na pasta de Inicialização do Windows (`Startup`), garantindo que o monitor inicie sempre que o computador for ligado.
4. Ao final, o instalador perguntará se deseja iniciar o monitoramento agora. Digite `S` e pressione **Enter**.

---

## 📤 Desinstalação e Interrupção

Caso queira parar o monitoramento ou remover a inicialização automática:

1. Dê um duplo clique no arquivo `desinstalar.bat`.
2. O script irá:
   - Remover o atalho da pasta de Inicialização do Windows.
   - Encerrar o processo `javaw.exe` que está executando o monitoramento em segundo plano.

---

## 🛠️ Execução Manual (Sem Instalador)

Se preferir gerenciar o monitor de forma manual pelo terminal:

**Compilar o código:**
```bash
javac main.java
```

**Iniciar exibindo o terminal (para testes e logs):**
```bash
java main
```

**Iniciar em segundo plano (silencioso):**
```bash
wscript.exe iniciar_silencioso.vbs
```
