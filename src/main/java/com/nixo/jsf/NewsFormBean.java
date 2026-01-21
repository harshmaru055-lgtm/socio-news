package com.nixo.jsf;

import com.nixo.ejb.impl.SharerBeanLocal;
import com.nixo.entity.News;
import com.nixo.entity.Users;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;

@Named
@RequestScoped
public class NewsFormBean {

    private String title;
    private String content;
    private String imageUrl;
    private String message;

    @EJB
    private SharerBeanLocal sharerBean;

    @Inject
    private RoleBean roleBean;

    public String submit() {
        Users u = roleBean.getCurrentUser();

        if (u == null) {
            message = "Login required.";
            return null;
        }

        if (title == null || title.trim().isEmpty()
                || content == null || content.trim().isEmpty()) {
            message = "Title and content required.";
            return null;
        }

        sharerBean.addNews(
                u.getUserId(),
                title.trim(),
                content.trim(),
                imageUrl == null ? "" : imageUrl.trim()
        );

        return "/pages/feed.xhtml?faces-redirect=true";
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

    public void delete(int newsId) {
        sharerBean.deleteNews(newsId);
        List<News> allNews = sharerBean.getSharerNews(roleBean.getCurrentUser().getUserId());
    }

}
