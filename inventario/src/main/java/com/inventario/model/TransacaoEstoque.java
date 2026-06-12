package com.inventario.model;

import java.time.LocalDate;

public class TransacaoEstoque {

    public enum Tipo { entrada, saida }

    private int       id;
    private int       produtoId;
    private String    produtoNome; // campo auxiliar para exibição
    private Tipo      tipoTransacao;
    private int       quantidade;
    private LocalDate dataTransacao;

    public TransacaoEstoque() {}

    public TransacaoEstoque(int produtoId, Tipo tipoTransacao,
                            int quantidade, LocalDate dataTransacao) {
        this.produtoId     = produtoId;
        this.tipoTransacao = tipoTransacao;
        this.quantidade    = quantidade;
        this.dataTransacao = dataTransacao;
    }

    // Getters e Setters
    public int  getId()       { return id; }
    public void setId(int id) { this.id = id; }

    public int  getProdutoId()           { return produtoId; }
    public void setProdutoId(int pid)    { this.produtoId = pid; }

    public String getProdutoNome()             { return produtoNome; }
    public void   setProdutoNome(String nome)  { this.produtoNome = nome; }

    public Tipo getTipoTransacao()              { return tipoTransacao; }
    public void setTipoTransacao(Tipo tipo)     { this.tipoTransacao = tipo; }

    public int  getQuantidade()           { return quantidade; }
    public void setQuantidade(int qtd)    { this.quantidade = qtd; }

    public LocalDate getDataTransacao()              { return dataTransacao; }
    public void      setDataTransacao(LocalDate d)   { this.dataTransacao = d; }

    @Override
    public String toString() {
        String produto = produtoNome != null ? produtoNome : "ID " + produtoId;
        String sinal   = tipoTransacao == Tipo.entrada ? "+" : "-";
        return String.format("[%d] %s | %s%d unid. | %s | %s",
                id, produto, sinal, quantidade, tipoTransacao, dataTransacao);
    }
}
