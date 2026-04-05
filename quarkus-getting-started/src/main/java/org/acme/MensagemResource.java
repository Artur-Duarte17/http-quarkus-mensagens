package org.acme;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.List;

@Path("/mensagens")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MensagemResource {

    @Inject
    MensagemStore store;

    @GET
    public List<Mensagem> listar() {
        return store.listar();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Mensagem mensagem = store.buscarPorId(id);

        if (mensagem == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Mensagem nao encontrada")
                    .type(MediaType.TEXT_PLAIN)
                    .build();
        }

        return Response.ok(mensagem).build();
    }

    @POST
    public Response criar(Mensagem novaMensagem, @Context UriInfo uriInfo) {
        Mensagem mensagem = store.salvar(novaMensagem);
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(mensagem.id)).build();
        return Response.created(uri).entity(mensagem).build();
    }

    @DELETE
    @Path("/{id}")
    public Response remover(@PathParam("id") Long id) {
        Mensagem mensagem = store.remover(id);

        if (mensagem == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Mensagem nao encontrada")
                    .type(MediaType.TEXT_PLAIN)
                    .build();
        }

        return Response.ok(mensagem).build();
    }
}
