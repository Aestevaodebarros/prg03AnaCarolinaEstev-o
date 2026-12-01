package br.com.ifba.usuario.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.usuario.interfaces.Autenticavel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import java.util.Objects;

/**
 * Classe base do domínio "usuário" do Sistema Acadêmico (SUAP-IFBA).
 *
 * Atividade 11:
 * - Task 02: guarda um {@link Endereco} como atributo (composição).
 * - Task 04: guarda um {@link StatusUsuario} (enum) em vez de String livre.
 *
 * {@link Aluno} e {@link Professor} herdam desta classe (Task 01). Usuario
 * continua concreta (não abstrata) de propósito: TelaLogin ainda cria um
 * Usuario "genérico" só com login/senha (não há repositório de usuários
 * para buscar um Aluno/Professor já cadastrado), e TelaCadastroUsuario cria
 * um Usuario genérico completo — nenhuma das duas telas precisou mudar.
 *
 * Atividade 14 - Task 02: classe central do domínio, mapeada como entidade
 * JPA. "usuario" sozinho colidiria com a palavra reservada USER em alguns
 * bancos (ex.: MySQL/Postgres), por isso @Table renomeia para "tb_usuario";
 * o mesmo vale para "senha" -> "nm_senha" só por padronização de prefixo
 * das colunas sensíveis do projeto. As demais colunas usam o nome padrão
 * (igual ao atributo), exceto dataNascimento, que no banco segue o padrão
 * snake_case (data_nascimento) em vez do camelCase do Java.
 *
 * Atividade 19 - Task 01: o campo {@code id} saiu daqui — agora vive em
 * {@link PersistenceEntity} (classe {@code @MappedSuperclass}), herdado
 * por toda entidade do projeto. {@code Usuario} continua expondo
 * {@code getId()} (herdado), só não o declara mais.
 *
 * Atividade 24 - Task 02: getters, setters, construtores, toString e
 * equals/hashCode viraram anotações do Lombok. Nenhuma anotação é
 * {@code @Data} no topo da classe: cada atributo declara só o que precisa
 * (login e id só têm getter; ver comentário em {@link #login}).
 */
@Entity
@Table(name = "tb_usuario")
// protected: so o JPA precisa deste construtor (ver comentario original na
// Atividade 14 - Task 05); fora do pacote nao se cria um Usuario "vazio".
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@AllArgsConstructor
// senha fica de fora para nunca vazar em log/depuracao.
@ToString(exclude = "senha")
// Identidade = login (ver Atividade 15 - Task 02, abaixo). NAO usamos
// exclude = "senha": isso faria nome, status, endereco... entrarem no equals,
// e dois objetos com o mesmo login (um recem-editado, outro vindo do banco)
// deixariam de ser "iguais" - alem de o hashCode mudar a cada setNome(...).
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Usuario extends PersistenceEntity implements Autenticavel {

    @Getter @Setter
    private String nome;

    @Getter @Setter
    @Column(unique = true, length = 11)
    private String cpf;

    @Getter @Setter
    private String genero;

    @Getter @Setter
    @Column(name = "data_nascimento")
    private String dataNascimento;

    @Getter @Setter
    private String telefone;

    @Getter @Setter
    @Column(unique = true)
    private String email;

    // So @Getter, sem @Setter: login e a chave de equals/hashCode e nao pode
    // mudar depois de criado.
    @Getter
    @NonNull
    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true)
    private String login;

    @Getter @Setter
    @NonNull
    @Column(name = "nm_senha", nullable = false)
    private String senha;

    @Getter @Setter
    @Embedded
    private Endereco endereco;

    @Getter @Setter
    @NonNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusUsuario status;

    /**
     * Construtor completo, usado no cadastro (Tela de Cadastro de Usuario).
     */
    public Usuario(String nome, String cpf, String genero, String dataNascimento,
                    String telefone, String email, String login, String senha) {
        this.nome = nome;
        this.cpf = cpf;
        this.genero = genero;
        this.dataNascimento = dataNascimento;
        this.telefone = telefone;
        this.email = email;
        this.login = Objects.requireNonNull(login, "login não pode ser nulo");
        this.senha = Objects.requireNonNull(senha, "senha não pode ser nula");
        this.status = StatusUsuario.ATIVO; // Task 05: nasce com o status correto
    }

    /**
     * Construtor simplificado, usado na Tela de Login, onde apenas login e
     * senha são digitados.
     */
    public Usuario(String login, String senha) {
        this(null, null, null, null, null, null, login, senha);
    }

    /**
     * Atividade 12 - Task 02 (método HERDADO): mensagem de boas-vindas
     * genérica, igual para qualquer tipo de usuário. Nem {@link Aluno} nem
     * {@link Professor} sobrescrevem este método — as duas subclasses usam
     * exatamente esta implementação, herdada sem alteração.
     */
    public String saudacao() {
        String nomeExibicao = (nome != null && !nome.isEmpty()) ? nome : login;
        return "Bem-vindo(a), " + nomeExibicao + "!";
    }

    /**
     * Atividade 12 - Task 02 (método SOBRESCRITO): descrição de perfil.
     * Aqui, na classe mãe, é só um valor "genérico" de fallback — cada
     * subclasse sobrescreve este método com {@code @Override} para devolver
     * sua própria descrição (polimorfismo).
     */
    public String descreverPerfil() {
        return "Usuario (login: " + login + ")";
    }

    /**
     * Implementação de Autenticavel. A comparação é feita inteiramente
     * dentro da classe, usando this.login e this.senha (que continuam
     * private): nenhum código externo precisa ler esses atributos para
     * saber se o acesso deve ser liberado.
     *
     * Atividade 13 - Task 02: o método devolve a mensagem em vez de
     * imprimi-la. Usuários com status diferente de ATIVO (ex.: INATIVO ou
     * PENDENTE) não conseguem autenticar, mesmo com a senha correta. Como
     * todo usuário nasce ATIVO por padrão, isso não muda o comportamento
     * de nenhuma tela existente — só passa a valer quando alguém chamar
     * setStatus(...) explicitamente.
     */
    @Override
    public String autenticar(String login, String senha) {
        boolean credenciaisConferem = login != null && senha != null
                && login.equals(this.login) && senha.equals(this.senha);
        if (credenciaisConferem && status == StatusUsuario.ATIVO) {
            return "Bem-vindo, " + login;
        }
        return "Acesso negado";
    }
}
