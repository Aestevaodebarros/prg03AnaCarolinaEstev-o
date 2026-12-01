# Atividade 24 - Lombok e log no projeto

Branch: `feature/atividade-24-spring-data`

## Perguntas de verificação
- **Quantas linhas apaguei?** **152** no commit todo (136 inseridas; ~16 líquidas porque acrescentei comentários, logs e config). Só nas entidades (`Usuario` + `PersistenceEntity`): **134 apagadas, 44 inseridas**.
- **A senha aparece em algum log?** Não. Nenhuma chamada de log recebe a senha ou o `Usuario` inteiro (só o login), `@ToString(exclude = "senha")` protege o `toString`, e na demonstração (`logs-demo.txt`) a senha de teste aparece **0 vezes**. Ver ressalvas abaixo.

## Task 01 - Dependência
`org.projectlombok:lombok` com `<scope>provided</scope>` (versão gerenciada pelo parent do Boot). Na IDE, ligue o *annotation processing* (IntelliJ: Settings > Build > Compiler > Annotation Processors > Enable). **O teste do `@Getter` na IDE é com você** — o Lombok real não roda neste ambiente.

## Task 02 - Entidades enxutas
```
 .gitignore                                         |   3 +
 pom.xml                                            |  12 ++
 .../infrastructure/entity/PersistenceEntity.java   |  12 +-
 .../java/br/com/ifba/usuario/entity/Usuario.java   | 166 +++++----------------
 .../com/ifba/usuario/service/UsuarioService.java   |  72 ++++++---
 .../com/ifba/usuario/validar/ValidadorUsuario.java |   8 +-
 src/main/resources/application.properties          |  15 ++
 7 files changed, 136 insertions(+), 152 deletions(-)
```
- `Usuario`: `@Getter @Setter` em cada atributo (`login`: só `@Getter`), `@NoArgsConstructor(access = PROTECTED)`, `@AllArgsConstructor`, `@ToString(exclude = "senha")`. Nenhum `@Data`.
- `PersistenceEntity` (`id`): só `@Getter`; o `setId` foi removido (nada o chamava).
- Os dois construtores escritos à mão (8 e 2 argumentos) ficaram: eles têm regra (`status = ATIVO`, `requireNonNull`).
- `@NonNull` em `login`, `senha` e `status` mantém as checagens de nulo que os setters/construtor tinham (a mensagem do setter muda para a padrão do Lombok).
- `Endereco` é `@Embeddable`, não `@Entity`, e tem equals próprio — não mexi.

### Desvio consciente: equals/hashCode
O enunciado pede `@EqualsAndHashCode(exclude = "senha")`. Isso faria nome, status, endereço etc. entrarem no `equals`: dois `Usuario` com o mesmo login (um recém-editado, outro vindo do banco) deixariam de ser iguais e o `hashCode` mudaria a cada `setNome(...)`. Hoje a identidade é o **login** (Atividade 15). Usei `@EqualsAndHashCode(onlyExplicitlyIncluded = true)` com `@EqualsAndHashCode.Include` só no `login` — a senha continua fora, e o comportamento não muda. **Nenhum teste cobre equals/hashCode**, então a suíte ficaria verde nos dois casos; por isso a decisão é de design, não de teste. Se o professor exigir o `exclude` literal, troque a anotação.

## Task 03 - A suíte não muda
`git diff --stat main..HEAD` (acima) **não lista nenhum arquivo de `src/test/`** (0 ocorrências). Suíte: 31/31 — ver `suite-de-testes-executada.txt`. Tire o print da barra verde no seu `mvn test`/IDE.

## Task 04 - @RequiredArgsConstructor
`UsuarioService` perdeu o construtor manual; `repository` é `final`. Não há `@Controller`/outros services no projeto (as telas Swing não são injetadas). **Print da tela abrindo: você precisa tirar** (`mvn spring-boot:run` com MySQL e a tabela criada).

## Task 05 - Log
Não havia `println` no projeto, então `@Slf4j` entrou onde há o que registrar: `UsuarioService` (INFO salvando/cadastrado, DEBUG consulta, WARN login repetido/inexistente, ERROR falha ao salvar com a exceção) e `ValidadorUsuario` (DEBUG `senha forte: true/false`, só o booleano). Sempre com `{}`. `application.properties` define o formato `HH:mm:ss NIVEL Classe : mensagem`, arquivo `logs/app.log` (já no `.gitignore`), nossas classes em DEBUG e Hibernate/Spring/Hikari em WARN, banner desligado. Demonstração: `logs-demo.txt`.

## O que NÃO foi verificado aqui
1. **Lombok real não rodou**: validei contra um "delombok" que escrevi para as anotações usadas. Se a IDE/Maven reclamar, é o primeiro suspeito.
2. A saída em `logs-demo.txt` usa outro provedor de log; o formato real do logback só você verá ao subir o app. `logs/app.log` não foi gerado aqui.
3. O `@DataJpaTest` (Atividade 23) continua só compilado.
4. O `git diff --stat` veio de um repositório-snapshot criado aqui: confira no seu repositório antes do PR.
5. O ERROR loga a exceção; mensagens de driver/banco podem citar valores de colunas únicas (login/cpf/email), nunca a senha.

## Fluxo de entrega
```
git checkout -b feature/atividade-24-spring-data
git add -A && git commit -m "refactor: Lombok nas entidades, @RequiredArgsConstructor e @Slf4j"
git push -u origin feature/atividade-24-spring-data   # PR -> revisar diff -> merge -> deletar branch
```
