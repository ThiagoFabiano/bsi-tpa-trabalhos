# Técnicas de Programação Avançadas - Trabalhos

## 📌 Sobre o Projeto
Este repositório reúne os trabalhos da disciplina de Técnicas de Programação Avançadas. No Trabalho 1 implementamos uma biblioteca própria de Lista Encadeada Genérica em Java (ordenada e não ordenada). No Trabalho 2 acrescentamos uma biblioteca de Árvore Binária de Busca genérica e analisamos, de forma matemática e empírica, a complexidade dos seus métodos em árvores perfeitamente balanceadas e em árvores degeneradas. Depois acrescentamos a Árvore AVL, que se rebalanceia a cada inserção e remoção, e comparamos o seu desempenho com o da árvore binária comum. No Trabalho 3 acrescentamos uma biblioteca de grafos genérica e um aplicativo que recomenda produtos num supermercado online ("quem leva este produto também leva"), a partir de dados reais de pedidos, com passeio aleatório com reinício.

As estruturas de dados ficam numa **biblioteca** separada, que não depende de nenhum aplicativo. Cada trabalho tem o **seu aplicativo**, que usa a biblioteca:

* o app de **contatos** (Trabalhos 1 e 2) gerencia contatos telefônicos carregados a partir de um arquivo texto, permitindo inserções, buscas e remoções. Ao iniciar, o usuário escolhe se os contatos serão guardados em listas (ordenadas ou não), em árvores binárias ou em árvores AVL;
* o app do **Trabalho 3** monta um grafo dirigido de produtos (aresta A → B com peso igual à confiança "quem compra A também compra B") a partir dos pedidos, mostra a vizinhança de um produto pelo caminhamento em largura e recomenda produtos pelo passeio aleatório com reinício.

## 👥 Componentes do Grupo
* Daniel Pinheiro
* Kaio Henrique da Silva Nezio
* Thiago Fabiano

## 📂 Organização do Repositório

```
biblioteca/src/        estruturas de dados reaproveitáveis (sem nada de domínio)
apps/contatos/         app de contatos (Trabalhos 1 e 2)
apps/trabalho-3/       app do Trabalho 3
docs/trabalho-1/       especificação e relatório do Trabalho 1
docs/trabalho-2/       especificação e relatórios do Trabalho 2
docs/trabalho-3/       especificação e relatório do Trabalho 3
Makefile               compila e executa tudo a partir da raiz
```

A biblioteca não importa nenhuma classe dos apps; os apps é que importam a biblioteca.

### Biblioteca (`biblioteca/src`)
* **`colecao`**: interface `IColecao.java`, que define os métodos obrigatórios das estruturas.
* **`listaencadeada`**: biblioteca de lista encadeada genérica (`ListaEncadeada.java` e `No.java`), do Trabalho 1.
* **`arvorebinaria`**: biblioteca de árvore binária de busca genérica. `ArvoreBinaria.java` especializa a `ArvoreBinariaBase.java` disponibilizada pelo professor; `ArvoreAVL.java` herda de `ArvoreBinaria`, sobrescreve `adicionar` e `remover` e rebalanceia a árvore com rotações; `No.java` é o nó da árvore (guarda também a altura, usada pela AVL).
* **`grafo`**: biblioteca de grafos genérica (Trabalho 3), representada por listas de adjacências. `Grafo.java` tem `adicionarVertice`, `adicionarAresta`, o caminhamento em largura (`caminharEmLargura`) e o passeio aleatório com reinício (`passeioAleatorio`); `Vertice.java` guarda o valor e a lista de arestas que saem dele; `Aresta.java` guarda o destino e o peso; `Visita.java` é o resultado do passeio (valor e número de visitas).

### App de contatos (`apps/contatos/src`), organizado no padrão MVC
* **`model`**: classe `Contato.java` e os comparadores `ComparatorContatoPorNome.java` e `ComparatorContatoPorTelefone.java`.
* **`view`**: `ContatoView.java`, responsável por toda a interação com o usuário no terminal (menus, leitura e mensagens).
* **`controller`**: `ContatoController.java`, que recebe a opção escolhida na view, chama o service e manda a view exibir o resultado.
* **`service`**: `ContatoService.java`, com as regras do programa (leitura do arquivo, telefone sem repetição, manter as duas coleções iguais) e a medição dos tempos; `Medicao.java` guarda o resultado de uma operação junto com o tempo gasto.
* **`app`**: `Main.java`, que pergunta qual estrutura usar e instancia as coleções, o service e o controller.
* **`util`**: geradores dos arquivos de entrada dos testes de desempenho:
  * `GeradorArquivos.java`: contatos com telefones embaralhados (usado no Trabalho 1);
  * `GeradorArquivosOrdenados.java`: telefones em ordem crescente, que geram uma árvore **degenerada**;
  * `GeradorArquivosBalanceados.java`: telefones numa ordem que gera uma árvore **perfeitamente balanceada**;
  * `GeradorNomes.java`: usado pelos dois geradores acima; sorteia nomes no formato "Nome Sobrenome Sobrenome" **sem repetir**, para que a árvore de nomes guarde todos os contatos (a árvore não aceita chaves repetidas).

Os arquivos de entrada ficam em `apps/contatos/entradas` (a pasta não vai para o git; os arquivos são criados pelos geradores).

### App do Trabalho 3 (`apps/trabalho-3/src`), organizado no padrão MVC
* **`model`**: `Produto.java` (id, nome e categoria), que é o valor guardado nos vértices, e `ComparatorProdutoPorId.java`.
* **`view`**: `RecomendacaoView.java`, com o menu e a leitura no terminal.
* **`controller`**: `RecomendacaoController.java`, que carrega os arquivos, conduz o menu e valida as entradas.
* **`service`**: `RecomendacaoService.java`, que monta o grafo, roda o caminhamento e o passeio e tira das recomendações os produtos da mesma categoria do produto de origem (substitutos).
* **`app`**: `Main.java`.
* **`util`**: `PreProcessamento.java` (com `ContagemProduto.java` e `Pedido.java`), programa separado que lê os dados reais em `apps/trabalho-3/dados-reais/`, calcula confiança e lift dos pares de produtos e grava `dados/produtos.csv` e `dados/arestas.csv`. Só vira aresta o par que aparece em pelo menos 7 pedidos e tem lift maior que 3.

## 📄 Formato do arquivo de entrada (app de contatos)
Um contato por linha, no formato `Nome;Telefone`:

```
Ana Silva;27900000123
Bruno Lima;27900004567
```

Linhas fora desse formato são ignoradas. Não pode haver dois contatos com o mesmo telefone.

## ⚙️ Como Rodar o Projeto

### Pré-requisitos
* Java Development Kit (JDK) 16 ou mais novo.

### Passo a passo (terminal)

1. Clone o repositório:
   ```bash
   git clone https://github.com/ThiagoFabiano/bsi-tpa-trabalhos.git
   cd bsi-tpa-trabalhos
   ```

   A branch `main` está na versão do Trabalho 3. A versão entregue em cada trabalho fica marcada por uma tag (`trabalho-1`, `trabalho-2` e `trabalho-3`); para abrir uma delas, use por exemplo `git checkout trabalho-2`.

2. **A partir da raiz do repositório**, compile e execute com o `make` (precisa do `make` instalado; no Windows, use o Git Bash ou o WSL):
   ```bash
   make executar-contatos
   ```

   Outros comandos do Makefile:
   ```bash
   make                          # compila a biblioteca e todos os apps
   make biblioteca               # compila só a biblioteca
   make gerar-ordenados          # gera ordenado_<tamanho>.txt (50000, 100000, 200000 e 400000)
   make gerar-balanceados        # gera balanceado_<tamanho>.txt (50000, 100000, 200000 e 400000)
   make gerar                    # gera os arquivos embaralhados do Trabalho 1 (entrada_<tamanho>.txt)
   make gerar TAMANHOS="1000"    # gera um arquivo embaralhado com o tamanho que quiser
   make preprocessar-trabalho-3  # gera os produtos e as arestas do Trabalho 3 a partir dos dados reais
   make executar-trabalho-3      # executa o app do Trabalho 3
   make limpar                   # apaga as pastas bin
   ```

   Sem o `make`, compile primeiro a biblioteca e depois o app, com a biblioteca no classpath. Linux ou macOS:
   ```bash
   javac -encoding UTF-8 -d biblioteca/bin $(find biblioteca/src -name "*.java")
   javac -encoding UTF-8 -cp biblioteca/bin -d apps/contatos/bin $(find apps/contatos/src -name "*.java")
   ```

   Windows (PowerShell):
   ```powershell
   javac -encoding UTF-8 -d biblioteca/bin (Get-ChildItem -Path biblioteca/src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
   javac -encoding UTF-8 -cp biblioteca/bin -d apps/contatos/bin (Get-ChildItem -Path apps/contatos/src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
   ```

   O `-encoding UTF-8` evita erro de compilação por causa dos acentos que existem nos comentários e nas mensagens do programa.

3. Execute de dentro da pasta do app, onde ficam os arquivos de entrada (no Windows, troque o `:` do classpath por `;`):
   ```bash
   cd apps/contatos
   java -cp bin:../../biblioteca/bin app.Main
   ```

   No Windows, se os acentos aparecerem trocados na tela, rode `chcp 65001` antes de executar.

4. O programa pergunta qual estrutura usar (1 - lista não ordenada, 2 - lista ordenada, 3 - árvore binária, 4 - árvore AVL) e mostra o menu com as opções de carregar arquivo, adicionar, pesquisar por nome, pesquisar por telefone, remover, alterar e sair. Na opção 1, informe o nome do arquivo (por exemplo `balanceado_50000.txt`); ele é procurado na pasta atual e em `entradas/`.

### Rodando pelo VS Code
Abra a pasta raiz do repositório, tenha o **Extension Pack for Java** instalado e informe as pastas de código-fonte em `.vscode/settings.json`:

```json
{
  "java.project.sourcePaths": ["biblioteca/src", "apps/contatos/src"]
}
```

Depois clique em **Run** acima do `main` da classe `apps/contatos/src/app/Main.java`. Como o VS Code executa a partir da raiz, na opção 1 informe o caminho completo do arquivo (por exemplo `apps/contatos/entradas/balanceado_50000.txt`).

## 🛒 Como rodar o app do Trabalho 3
A partir da raiz do repositório:

```bash
make preprocessar-trabalho-3   # (só com os dados reais) lê apps/trabalho-3/dados-reais e grava dados/produtos.csv e dados/arestas.csv (~4 s)
make executar-trabalho-3       # monta o grafo (~20 s) e abre o menu
```

O repositório traz só os arquivos gerados (`apps/trabalho-3/dados/produtos.csv` e `dados/arestas.csv`), que bastam para o `make executar-trabalho-3`. Os dados recebidos do parceiro (`apps/trabalho-3/dados-reais/`) não são publicados, porque identificam a rede de supermercados; sem eles, o `make preprocessar-trabalho-3` não roda.

O menu tem as opções: 1 - adicionar produto, 2 - adicionar ligação entre produtos (com a confiança, entre 0 e 1), 3 - ver a vizinhança de um produto (caminhamento em largura até a camada 2), 4 - recomendar produtos (os cinco mais visitados no passeio, fora da categoria do produto) e 5 - sair. Exemplos de ids para testar: `83636` (carvão), `54502` (sabão em pó), `18752` (tomate) e `24622` (Hot Pocket, de vizinhança pequena). Os produtos e ligações acrescentados pelo menu valem só durante a execução.

## 📊 Como refazer os testes de desempenho (Trabalho 2)
A partir da raiz do repositório, gere os arquivos:

```bash
make gerar-ordenados
make gerar-balanceados
```

Cada gerador mostra, para cada arquivo, o **telefone de pior caso**, isto é, a folha mais distante da raiz na árvore indexada por telefone. No arquivo ordenado é o último telefone; no balanceado é uma folha do último nível.

Para cada arquivo:
1. rode `make executar-contatos` e escolha a opção 3 (árvore binária) ou a opção 4 (árvore AVL; nos testes do relatório, só com os arquivos ordenados);
2. na opção 1, informe o nome do arquivo e anote o tempo de montagem;
3. na opção 4, pesquise o telefone de pior caso e anote o tempo e o nome exibido;
4. na opção 3, pesquise esse nome e anote o tempo;
5. na opção 5, remova o telefone de pior caso e anote o tempo.

> Atenção: a montagem da árvore a partir dos arquivos **ordenados** demora, porque a árvore fica
> degenerada e cada inserção percorre todos os nós já inseridos (O(n²)). Com 200.000 contatos leva
> cerca de 10 minutos e com 400.000 cerca de 50 minutos. Com os arquivos **balanceados** leva menos de um segundo. Na árvore AVL, mesmo os arquivos ordenados levam menos de um segundo, porque ela nunca fica degenerada.
