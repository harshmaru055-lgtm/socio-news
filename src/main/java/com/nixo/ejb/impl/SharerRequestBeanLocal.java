package com.nixo.ejb.impl;

import com.nixo.entity.SharerRequests;
import java.util.List;
import jakarta.ejb.Local;

@Local
public interface SharerRequestBeanLocal {

    boolean hasPendingRequest(int userId);

    SharerRequests submitRequest(int userId, String reason);

    SharerRequests findById(int id);

    List<SharerRequests> getPendingRequests();

    String getUserRequestStatus(int userId);
    
    void updateStatus(int requestId, String status);

    void createRequest(int userId, String reason);

    SharerRequests getLatestRequest(int userId);

    void approveRequest(int requestId);

    void rejectRequest(int requestId);
}
