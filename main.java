import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;

public class main {
    public static void main(String[] args) {
        // 1. Defina a pasta que será monitorada (origem)
        String caminhoOrigem = "C:\\ProgramData\\Procad\\Promob Studio Bartz\\Clientes";

        // 2. Defina a pasta de destino (onde os arquivos serão movidos/recortados)
        String caminhoDestino = "C:\\Users\\Ralf\\Desktop\\destino";

        Path pastaOrigem = Paths.get(caminhoOrigem);
        Path pastaDestino = Paths.get(caminhoDestino);

        // Verifica se as pastas existem antes de começar
        if (!Files.exists(pastaOrigem) || !Files.isDirectory(pastaOrigem)) {
            System.err.println("Erro: A pasta de origem não existe ou não é um diretório!");
            return;
        }
        if (!Files.exists(pastaDestino) || !Files.isDirectory(pastaDestino)) {
            System.err.println("Erro: A pasta de destino não existe ou não é um diretório!");
            return;
        }

        System.out.println("Iniciando monitoramento na pasta: " + pastaOrigem.toAbsolutePath());
        System.out.println("Os arquivos criados serão movidos para: " + pastaDestino.toAbsolutePath());

        try {
            // 3. Cria o serviço de monitoramento (WatchService)
            WatchService watchService = FileSystems.getDefault().newWatchService();

            // 4. Registra a pasta de origem para escutar apenas eventos de CRIAÇÃO de arquivos (ENTRY_CREATE)
            pastaOrigem.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);

            // 5. Loop infinito para manter o monitoramento ativo
            while (true) {
                WatchKey key;
                try {
                    // O método .take() bloqueia a execução do código até que um novo arquivo apareça
                    key = watchService.take();
                } catch (InterruptedException e) {
                    System.out.println("Monitoramento interrompido.");
                    break;
                }

                // Analisa todos os eventos que ocorreram na pasta
                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();

                    // Se for um evento de criação de arquivo/pasta
                    if (kind == StandardWatchEventKinds.ENTRY_CREATE) {
                        // Pega o nome do arquivo recém-criado
                        Path nomeArquivo = (Path) event.context();
                        
                        Path arquivoOrigem = pastaOrigem.resolve(nomeArquivo);
                        Path arquivoDestino = pastaDestino.resolve(nomeArquivo);

                        System.out.println("Novo arquivo detectado: " + nomeArquivo);

                        // Como o evento dispara assim que o arquivo começa a ser criado,
                        // arquivos grandes podem ainda estar sendo gravados/copiados.
                        // Usamos uma lógica de retentativa para evitar erros de arquivo bloqueado.
                        moverArquivoComRetentativa(arquivoOrigem, arquivoDestino);
                    }
                }

                // Reseta a chave para continuar recebendo novos eventos. 
                // Se falhar (retornar false), significa que o diretório não está mais acessível.
                boolean valid = key.reset();
                if (!valid) {
                    System.err.println("A pasta monitorada não está mais disponível.");
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println("Erro no serviço de monitoramento: " + e.getMessage());
        }
    }

    /**
     * Tenta mover o arquivo. Se o arquivo estiver bloqueado (sendo copiado por exemplo),
     * aguarda 1 segundo e tenta novamente, até 5 vezes.
     */
    private static void moverArquivoComRetentativa(Path origem, Path destino) {
        int tentativas = 5;
        boolean sucesso = false;

        while (!sucesso && tentativas > 0) {
            try {
                // Aguarda um pequeno instante antes de tentar (especialmente na primeira vez)
                // para dar tempo do arquivo começar a ser liberado pelo sistema operacional.
                TimeUnit.MILLISECONDS.sleep(500);

                // Files.move recorta da origem e cola no destino.
                // StandardCopyOption.REPLACE_EXISTING substitui no destino se já existir.
                Files.move(origem, destino, StandardCopyOption.REPLACE_EXISTING);
                System.out.println(" -> Arquivo recortado e movido com sucesso!");
                sucesso = true;

            } catch (IOException e) {
                tentativas--;
                if (tentativas > 0) {
                    System.out.println(" -> Arquivo ainda ocupado ou sendo gravado. Tentando novamente em 1 segundo... (Tentativas restantes: " + tentativas + ")");
                    try {
                        TimeUnit.SECONDS.sleep(1);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    System.err.println(" -> Falha ao mover o arquivo após 5 tentativas: " + e.getMessage());
                }
            } catch (InterruptedException e) {
                System.err.println(" -> A operação de movimentação foi interrompida.");
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}


