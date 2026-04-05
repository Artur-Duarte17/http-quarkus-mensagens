package org.acme;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@ApplicationScoped
public class MensagemStore {

    private final List<Mensagem> mensagens = new ArrayList<>();
    private final AtomicLong proximoId = new AtomicLong(1);

    public synchronized List<Mensagem> listar() {
        return new ArrayList<>(mensagens);
    }

    public synchronized Mensagem buscarPorId(Long id) {
        for (Mensagem mensagem : mensagens) {
            if (mensagem.id.equals(id)) {
                return mensagem;
            }
        }
        return null;
    }

    public synchronized Mensagem salvar(Mensagem novaMensagem) {
        Mensagem mensagem = new Mensagem();
        mensagem.id = proximoId.getAndIncrement();
        mensagem.remetente = novaMensagem == null ? null : novaMensagem.remetente;
        mensagem.conteudo = novaMensagem == null ? null : novaMensagem.conteudo;
        mensagem.timestamp = LocalDateTime.now();
        mensagens.add(mensagem);
        return mensagem;
    }

    public synchronized Mensagem remover(Long id) {
        for (int i = 0; i < mensagens.size(); i++) {
            Mensagem mensagem = mensagens.get(i);
            if (mensagem.id.equals(id)) {
                mensagens.remove(i);
                return mensagem;
            }
        }
        return null;
    }

    public synchronized void limpar() {
        mensagens.clear();
        proximoId.set(1);
    }
}
