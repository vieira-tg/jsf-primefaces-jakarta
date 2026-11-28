-- Schema inicial da demonstração.
-- Nenhum dado real: o seed é gerado pela aplicação no perfil de desenvolvimento.

create sequence cliente_seq start with 1 increment by 50;
create sequence pedido_seq start with 1 increment by 50;

create table cliente (
    id            bigint       not null,
    nome          varchar(120) not null,
    tipo_pessoa   varchar(10)  not null,
    documento     varchar(14)  not null,
    email         varchar(160) not null,
    telefone      varchar(20),
    cidade        varchar(120) not null,
    uf            varchar(2)   not null,
    data_cadastro date         not null,
    ativo         boolean      not null default true,
    version       bigint       not null default 0,
    constraint pk_cliente primary key (id),
    constraint uk_cliente_documento unique (documento),
    constraint ck_cliente_tipo_pessoa check (tipo_pessoa in ('FISICA', 'JURIDICA')),
    constraint ck_cliente_uf check (char_length(uf) = 2)
);

create table pedido (
    id          bigint        not null,
    numero      varchar(20)   not null,
    cliente_id  bigint        not null,
    data_pedido date          not null,
    valor_total numeric(12,2) not null,
    status      varchar(20)   not null,
    version     bigint        not null default 0,
    constraint pk_pedido primary key (id),
    constraint uk_pedido_numero unique (numero),
    constraint fk_pedido_cliente foreign key (cliente_id) references cliente (id),
    constraint ck_pedido_status check (status in ('RASCUNHO', 'CONFIRMADO', 'ENVIADO', 'ENTREGUE', 'CANCELADO')),
    constraint ck_pedido_valor check (valor_total >= 0)
);

-- Índices para os filtros e ordenações mais comuns da listagem.
create index ix_cliente_nome on cliente (lower(nome));
create index ix_cliente_cidade on cliente (lower(cidade));
create index ix_cliente_email on cliente (lower(email));
create index ix_cliente_uf on cliente (uf);
create index ix_cliente_data_cadastro on cliente (data_cadastro);
create index ix_cliente_ativo on cliente (ativo);
create index ix_pedido_cliente on pedido (cliente_id);
create index ix_pedido_data on pedido (data_pedido);
create index ix_pedido_status on pedido (status);
