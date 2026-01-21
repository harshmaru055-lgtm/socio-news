package com.nixo.rest;

import com.nixo.ejb.impl.SharerRequestBeanLocal;
import com.nixo.ejb.impl.UserBeanLocal;
import com.nixo.entity.SharerRequests;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("sharer-requests")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SharerRequestResource {

    @EJB
    private SharerRequestBeanLocal reqBean;

    @EJB
    private UserBeanLocal userBean;

    public static class ApplyReq {
        public Integer userId;
        public String reason;
    }

    @POST
    @Path("apply")
    public Response apply(ApplyReq r) {
        if (r == null || r.userId == null) return Response.status(Response.Status.BAD_REQUEST).entity("Missing fields").build();
        if (reqBean.hasPendingRequest(r.userId)) return Response.status(Response.Status.CONFLICT).entity("Pending request exists").build();
        SharerRequests created = reqBean.submitRequest(r.userId, r.reason == null ? "" : r.reason);
        if (created == null) return Response.status(Response.Status.BAD_REQUEST).entity("User not found").build();
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    @Path("status/{userId}")
    public Response getStatus(@PathParam("userId") int userId) {
        String s = reqBean.getUserRequestStatus(userId);
        return Response.ok(s == null ? "" : s).build();
    }

    @GET
    @Path("pending")
    public Response pending() {
        List<SharerRequests> list = reqBean.getPendingRequests();
        return Response.ok(list).build();
    }

    @POST
    @Path("{id}/approve")
    public Response approve(@PathParam("id") int id) {
        reqBean.updateStatus(id, "approved");

        SharerRequests r = reqBean.findById(id);
        if (r != null) {
            userBean.setUserRole(r.getUserId().getUserId(), 2); // 2 = sharer
        }
        return Response.noContent().build();
    }

    @POST
    @Path("{id}/reject")
    public Response reject(@PathParam("id") int id) {
        reqBean.updateStatus(id, "rejected");
        return Response.noContent().build();
    }
}
