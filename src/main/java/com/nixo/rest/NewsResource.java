package com.nixo.rest;

import com.nixo.ejb.impl.SharerBeanLocal;
import com.nixo.ejb.impl.ReceiverBeanLocal;
import com.nixo.ejb.impl.UserBeanLocal;
import com.nixo.entity.News;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("news")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NewsResource {

    @EJB
    private SharerBeanLocal sharerBean;

    @EJB
    private ReceiverBeanLocal receiverBean;

    @EJB
    private UserBeanLocal userBean;

    public static class CreateNewsReq {

        public Integer sharerUserId;
        public String title;
        public String content;
        public String imageUrl;
    }

    @GET
    public Response listAll() {
        List<News> all = receiverBean.getAllNews();
        return Response.ok(all).build();
    }

    @GET
    @Path("search")
    public Response search(@QueryParam("q") String q) {
        List<News> res = receiverBean.searchNews(q == null ? "" : q);
        return Response.ok(res).build();
    }

    @GET
    @Path("sharer/{userId}")
    public Response listBySharer(@PathParam("userId") int userId) {
        List<News> list = sharerBean.getSharerNews(userId);
        return Response.ok(list).build();
    }

    @POST
    public Response createNews(CreateNewsReq req) {
        if (req == null || req.sharerUserId == null || req.title == null || req.content == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Missing fields").build();
        }

        if (userBean.findById(req.sharerUserId) == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Sharer user not found").build();
        }

        sharerBean.addNews(req.sharerUserId, req.title, req.content, req.imageUrl == null ? "" : req.imageUrl);
        return Response.status(Response.Status.CREATED).build();
    }

    @PUT
    @Path("{id}")
    public Response updateNews(@PathParam("id") int id, CreateNewsReq req) {
 
        sharerBean.editNews(id, req.title, req.content, req.imageUrl);
        return Response.ok().build();
    }

    @DELETE
    @Path("{id}")
    public Response deleteNews(@PathParam("id") int id) {
        sharerBean.deleteNews(id);
        return Response.noContent().build();
    }

    @POST
    @Path("{newsId}/like/{userId}")
    public Response toggleLike(@PathParam("newsId") int newsId, @PathParam("userId") int userId) {
        boolean liked = receiverBean.toggleLike(userId, newsId);
        return Response.ok(liked).build();
    }

    @GET
    @Path("{id}")
    public Response getById(@PathParam("id") int id) {
        News n = sharerBean.findNewsById(id);
        if (n == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(n).build();
    }

    @GET
    @Path("{newsId}/likes")
    public Response getLikes(@PathParam("newsId") int newsId) {
        News n = sharerBean.findNewsById(newsId);
        if (n == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        Integer likes = n.getLikes() == null ? 0 : n.getLikes();
        return Response.ok(likes).build();
    }

}
