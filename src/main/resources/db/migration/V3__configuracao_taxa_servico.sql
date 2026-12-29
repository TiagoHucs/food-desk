-- Quem já usava o sistema continua com a taxa de serviço habilitada.
alter table estabelecimento add column taxa_servico_habilitada boolean default true not null;
