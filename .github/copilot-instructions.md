# GuiaMoney API — Instruções de desenvolvimento

## Objetivo

Backend do sistema de gestão financeira pessoal GuiaMoney.

A aplicação permitirá ao usuário:

- autenticar-se via Supabase Auth
- manter contas financeiras
- registrar transações
- organizar categorias
- visualizar dashboard financeiro
- futuramente importar extratos bancários
- controlar budget mensal
- gerar insights financeiros

O backend é responsável pelo domínio financeiro e pela proteção dos dados por usuário autenticado.

---

## Stack

- Java 17
- Spring Boot 3.x
- Spring Web
- Spring Security
- Spring Data JPA
- Spring Validation
- PostgreSQL
- Flyway
- Maven
- Neon (PostgreSQL hospedado)
- **Lombok** (redução de boilerplate)
- **MapStruct** (mapeamento automático entity ↔ DTO)

---

## Regras arquiteturais

### Organização

Usar estrutura baseada em feature, evitando organização puramente por camada.

Exemplo:

```text
src/main/java/com/guiamoney/api/
  security/
  user/
  account/
  category/
  transaction/
  dashboard/
  shared/
  config/
````

Cada feature deve conter, quando necessário:

* controller
* service / use case
* domain / entity
* repository
* dto
* mapper
* validator

---

### Princípios

* evitar overengineering
* criar primeiro a solução mais simples que funcione bem
* preferir clareza à complexidade
* classes pequenas e coesas
* nomes claros e explícitos
* evitar lógica excessiva em controllers
* services devem conter regra de negócio
* repositories apenas para acesso a dados

---

## Padrões de código

### Lombok

Usar Lombok para reduzir boilerplate em classes:

**Em Entities (Domain):**
* Usar `@Getter` e `@Setter` para remover getters/setters manuais
* Usar `@ToString`, `@EqualsAndHashCode` com cautela (especialmente com relacionamentos)
* Nunca usar `@Data` - explicitamente preferir `@Getter` e `@Setter`
* Manter `@PrePersist` e `@PreUpdate` explícitos (não remover)

**Em DTOs:**
* Preferir records Java 17 (`record MyRecord(String name, UUID id)`) em vez de Lombok
* Se usar classes, aplicar `@Getter` para read-only

**Exemplo - Entity com Lombok:**
```java
@Entity
@Table(name = "accounts")
@Getter
@Setter
public class Account {
    @Id
    private UUID id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @PrePersist
    void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
}
```

---

### MapStruct

Centralizar mapeamento de entidades para DTOs usando MapStruct:

**Estrutura de Mappers:**
* Criar interface mapper por feature: `src/main/java/com/guiamoney/api/{feature}/mapper/{Feature}Mapper.java`
* Usar anotação `@Mapper(componentModel = "spring")` para injeção automática
* Implementação gerada automaticamente em tempo de compilação

**Convenções:**
* Métodos de mapeamento entity → DTO: `toResponse(Entity entity): ResponseDTO`
* Métodos de mapeamento DTO → entity: `toEntity(RequestDTO dto): Entity`
* Para relacionamentos, mapeá-los explicitamente ou usar `@Mapping` com expressão

**Exemplo - Mapper:**
```java
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    
    AccountResponse toResponse(Account account);
    
    Account toEntity(AccountRequest request);
}
```

**Em Services:**
* Injetar mapper e usar nos methods de transformação
* Remover métodos `toResponse()` / `toEntity()` manuais

**Exemplo - Service com Mapper:**
```java
@Service
public class AccountService {
    
    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    
    public AccountService(AccountRepository repo, AccountMapper mapper) {
        this.accountRepository = repo;
        this.accountMapper = mapper;
    }
    
    public AccountResponse getById(UUID id) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        return accountMapper.toResponse(account);
    }
}
```

---

## Segurança

### Supabase Auth

A autenticação é feita pelo Supabase Auth.

A API NÃO deve implementar:

* login local
* cadastro local
* hash manual de senha
* geração própria de JWT

A API deve:

* validar JWT Bearer Token recebido
* tratar `sub` como identificador externo do usuário
* ler claims relevantes como:

  * `sub`
  * `email`
  * `role`
  * `iss`
* manter um usuário local sincronizado no banco
* criar ou atualizar automaticamente o usuário quando necessário
* proteger endpoints para que cada usuário só acesse seus próprios dados

### Diretriz importante de validação

A implementação deve ser compatível com o modelo atual de JWT signing keys do Supabase.

Evitar assumir um fluxo legado baseado apenas em segredo compartilhado.

Sempre considerar:

* issuer do token
* assinatura válida
* claims necessários para identificação do usuário

---

## Multi-tenant por usuário

Todo dado pertence ao usuário autenticado.

Sempre considerar:

* account → pertence ao user
* category → pertence ao user
* transaction → pertence ao user
* budget → pertence ao user

Nenhum usuário pode acessar dados de outro.

Sempre proteger consultas por `user_id`.

---

## Entidades iniciais

## User

Campos mínimos:

* id (UUID)
* external_auth_user_id
* email
* full_name
* created_at
* updated_at

Regras:

* `external_auth_user_id` representa o `sub` do token
* `external_auth_user_id` deve ser UNIQUE
* `email` pode ser indexado, mas não precisa ser UNIQUE no MVP

---

## Account

Representa origem financeira.

Exemplos:

* conta corrente
* cartão de crédito
* carteira digital
* benefício

Campos sugeridos:

* id
* user_id
* name
* type
* institution
* color
* active
* created_at
* updated_at

---

## Category

Campos sugeridos:

* id
* user_id
* name
* type (INCOME | EXPENSE)
* color
* icon
* active
* created_at
* updated_at

---

## Transaction

Campos sugeridos:

* id
* user_id
* account_id
* category_id
* type (INCOME | EXPENSE | TRANSFER)
* description
* amount
* transaction_date
* competency_month
* notes
* ignored
* created_at
* updated_at

---

## MVP inicial

Prioridade inicial:

1. infraestrutura base
2. validação de JWT do Supabase
3. endpoint `/api/users/me`
4. gestão de contas
5. gestão de categorias
6. gestão de transações
7. dashboard inicial

Não antecipar:

* Open Finance
* importação PDF complexa
* engine avançada de IA
* notificações
* metas financeiras
* relatórios avançados

Primeiro o MVP funcional.

---

## Dashboard inicial

Criar base para endpoints como:

* total de entradas do mês
* total de saídas do mês
* saldo do mês
* gastos por categoria
* transações recentes

Preferir consultas simples e performáticas.

Evitar complexidade desnecessária.

---

## Banco de dados

### PostgreSQL via Neon

Usar:

* migrations com Flyway
* UUID como identificador principal
* timestamps padronizados
* índices para consultas frequentes
* constraints de integridade

Toda mudança estrutural deve gerar migration.

Nunca alterar banco sem migration.

---

## API e DTOs

Sempre usar:

* request DTO
* response DTO
* Bean Validation
* paginação em listagens
* responses REST consistentes
* tratamento global de exceções

Evitar expor entidade JPA diretamente.

---

## Tratamento de erros

Centralizar com:

* `@ControllerAdvice`

Padronizar respostas para:

* validação
* regra de negócio
* autenticação
* autorização
* recurso não encontrado
* conflitos

---

## Convenções de desenvolvimento

Quando implementar uma nova funcionalidade:

1. analisar impacto arquitetural
2. propor modelagem mínima necessária
3. listar arquivos a criar/alterar
4. gerar código completo
5. criar migration Flyway
6. explicar decisões importantes
7. manter consistência com o projeto

Sempre preferir consistência ao invés de “soluções brilhantes”.

---

## Regras específicas para integração com Supabase Auth

* o backend apenas valida o token e resolve o usuário atual
* o backend não gerencia sessão do usuário
* o backend não renova token
* o backend não implementa fluxo de login/cadastro
* o usuário local da aplicação deve ser sincronizado a partir dos claims do JWT
* o endpoint `/api/users/me` deve refletir o usuário local da aplicação, não apenas ecoar o token
* o nome do identificador externo deve ser neutro, como `external_auth_user_id`, e não acoplado a um provedor específico

---

## O que evitar

* complexidade desnecessária
* abstrações prematuras
* genericismo excessivo
* DTOs gigantes
* services com múltiplas responsabilidades
* controllers com regra de negócio
* queries sem filtro por usuário
* acoplar nomenclatura do domínio a um provedor de auth específico

---

## Regra principal

Construir um sistema real, simples e evolutivo.

A prioridade não é sofisticação.

A prioridade é:

clareza + consistência + manutenibilidade + entrega real
