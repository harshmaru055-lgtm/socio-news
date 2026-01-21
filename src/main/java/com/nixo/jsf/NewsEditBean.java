package com.nixo.jsf;

import com.nixo.ejb.impl.SharerBeanLocal;
import com.nixo.entity.News;
import com.nixo.entity.Users;
import jakarta.ejb.EJB;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Map;

@Named
@ViewScoped
public class NewsEditBean implements Serializable {

    private Integer newsId;
    private String title;
    private String content;
    private String imageUrl;
    private String message;

    @EJB
    private SharerBeanLocal sharerBean;

    @Inject
    private RoleBean roleBean;

    public void load() {

        try {
            Users u = roleBean.getCurrentUser();
            if (u == null) {
                FacesContext.getCurrentInstance()
                        .getExternalContext()
                        .redirect("login.xhtml");
                return;
            }

            Map<String, String> params = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getRequestParameterMap();

            if (!params.containsKey("id")) {
                redirectFeed();
                return;
            }

            newsId = Integer.valueOf(params.get("id"));
            News n = sharerBean.findNewsById(newsId);

            if (n == null) {
                redirectFeed();
                return;
            }

            boolean isAdmin = roleBean.isAdmin();
            boolean isOwner = roleBean.isSharer()
                    && n.getSharerId().getUserId().equals(u.getUserId());

            if (!isAdmin && !isOwner) {
                FacesContext.getCurrentInstance()
                        .getExternalContext()
                        .redirect("unauthorized.xhtml");
                return;
            }

            title = n.getTitle();
            content = n.getContent();
            imageUrl = n.getImageUrl();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String update() {

        if (newsId == null) {
            message = "Invalid news ID.";
            return null;
        }

        sharerBean.editNews(newsId, title, content, imageUrl);

        return "/pages/feed.xhtml?faces-redirect=true";
    }

    private void redirectFeed() {
        try {
            FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .redirect("feed.xhtml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Integer getNewsId() {
        return newsId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getMessage() {
        return message;
    }
}
