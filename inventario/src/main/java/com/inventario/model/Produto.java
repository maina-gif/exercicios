package com.inventario.model;

import java.math.BigDecimal;

public class Produto {

    private int        id;
    private String     nome;
    private String     descricao;
    private BigDecimal precoCompra;
    private BigDecimal precoVenda;
    private int        fornecedorId;
    private String     fornecedorNome; // campo auxiliar para exibição

    public Produto() {}

    public Produto(String nome, String descricao,
                   BigDecimal precoCompra, BigDecimal precoVenda,
                   int fornecedorId) {
        this.nome         = nome;
        this.descricao    = descricao;
        this.precoCompra  = precoCompra;
        this.precoVenda   = precoVenda;
        this.fornecedorId = fornecedorId;
    }

    // Getters e Setters
    public int    getId()       { return id; }
    public void   setId(int id) { this.id = id; }

    public String getNome()            { return nome; }
    public void   setNome(String nome) { this.nome = nome; }

    public String getDescricao()               { return descricao; }
    public void   setDescricao(String d)       { this.descricao = d; }

    public BigDecimal getPrecoCompra()                   { return precoCompra; }
    public void       setPrecoCompra(BigDecimal preco)   { this.precoCompra = preco; }

    public BigDecimal getPrecoVenda()                  { return precoVenda; }
    public void       setPrecoVenda(BigDecimal preco)  { this.precoVenda = preco; }

    public int  getFornecedorId()              { return fornecedorId; }
    public void setFornecedorId(int fid)       { this.fornecedorId = fid; }

    public String getFornecedorNome()                    { return fornecedorNome; }
    public void   setFornecedorNome(String nome)         { this.fornecedorNome = nome; }

    @Override
    public String toString() {
        return String.format("[%d] %-20s | Venda: R$ %8.2f | Fornecedor: %s",
                id, nome, precoVenda, fornecedorNome != null ? fornecedorNome : String.valueOf(fornecedorId));
    }
}
