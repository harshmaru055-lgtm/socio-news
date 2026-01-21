package com.nixo.jsf;

import com.nixo.ejb.impl.SharerRequestBeanLocal;
import com.nixo.entity.SharerRequests;
import com.nixo.entity.Users;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;

@Named
@RequestScoped
public class SharerRequestViewBean {

    @EJB
    private SharerRequestBeanLocal sharerRequestBean;

    @Inject
    private RoleBean roleBean;

    private Users currentUser;
    private SharerRequests latestRequest;
    private String reason;
    private String message;

    @PostConstruct
    public void init() {
        currentUser = roleBean.getCurrentUser();
        if (currentUser != null) {
            latestRequest = sharerRequestBean.getLatestRequest(currentUser.getUserId());
        }
    }

    public boolean isCanApply() {
        if (currentUser == null) return false;
        if (latestRequest == null) return true;
        String st = latestRequest.getStatus();
        return "REJECTED".equalsIgnoreCase(st); // can re-apply after reject
    }

    public String getStatusMessage() {
        if (latestRequest == null) return "No sharer request submitted yet.";
        return "Latest request status: " + latestRequest.getStatus();
    }

    public void apply() {
        if (currentUser == null) {
            message = "Please login first.";
            return;
        }
        if (!isCanApply()) {
            message = "You already have a pending/approved request.";
            return;
        }
        sharerRequestBean.createRequest(currentUser.getUserId(), reason);
        message = "Request submitted successfully.";
        latestRequest = sharerRequestBean.getLatestRequest(currentUser.getUserId());
    }

    public List<SharerRequests> getPendingRequests() {
        return sharerRequestBean.getPendingRequests();
    }

    public void approve(int requestId) {
        sharerRequestBean.approveRequest(requestId);
    }

    public void reject(int requestId) {
        sharerRequestBean.rejectRequest(requestId);
    }

    // getters & setters
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getMessage() { return message; }
}
