# FoodDesk

Gestão de bares e pequenos restaurantes direto na tela do celular.

## O que já faz

- **Mesas:** mostra quais estão livres ou ocupadas, o total em aberto e desde quando. Permite adicionar e remover mesas.
- **Comandas:** várias por mesa, ou no balcão. Lançamento de itens com um toque e busca no cardápio.
- **Fechamento:** taxa de serviço opcional (10%) e forma de pagamento (Pix, crédito, débito ou dinheiro).
- **Cardápio:** cadastro e edição de produtos por categoria, com opção de marcar como indisponível.

Ainda não há login, relatórios de vendas, tela de cozinha nem controle de estoque.

## Como rodar

Precisa do JDK 17 ou mais novo (`java -version` para conferir). O Maven é baixado sozinho na primeira vez.

No Windows (PowerShell), dentro desta pasta:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS: `sh mvnw spring-boot:run`

Depois abra <http://localhost:8080>.

### Abrir no celular

1. Conecte o celular na mesma rede Wi-Fi do computador.
2. No computador, rode `ipconfig` e anote o "Endereço IPv4" (ex.: `192.168.0.10`).
3. No celular, abra `http://192.168.0.10:8080`.

Se não abrir, libere o Java no firewall do Windows para redes privadas.

**Atenção:** como ainda não há login, qualquer pessoa na mesma rede consegue usar o sistema.
Não o exponha na internet nem em um Wi-Fi aberto a clientes.

## Banco de dados

H2, gravado na pasta `data/` (criada na primeira execução).

Na primeira execução são criados 8 mesas e um cardápio de exemplo, com preços fictícios.
Para começar vazio, defina `fooddesk.dados-exemplo=false` em `src/main/resources/application.properties`
antes da primeira execução.

Mudanças na estrutura do banco entram como novos arquivos em `src/main/resources/db/migration`
(`V2__descricao.sql`, e assim por diante). Não edite um arquivo que já foi executado.

## Testes

```powershell
.\mvnw.cmd test
```

## Organização

```
src/main/java/br/com/fooddesk
├── cardapio/   produtos e categorias
├── comanda/    comandas, itens e pagamento
├── mesa/       salão
└── comum/      erros e dados de exemplo
src/main/resources
├── templates/  telas Thymeleaf
└── static/     CSS e JavaScript
```
