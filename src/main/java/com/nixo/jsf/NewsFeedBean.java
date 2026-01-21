package com.nixo.jsf;

import com.nixo.ejb.impl.NewsBeanLocal;
import com.nixo.ejb.impl.ReceiverBeanLocal;
import com.nixo.ejb.impl.SharerBeanLocal;
import com.nixo.entity.News;
import com.nixo.entity.Users;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import jakarta.faces.context.FacesContext;

@Named("newsFeedBean")
@ViewScoped
public class NewsFeedBean implements Serializable {

    @EJB
    private NewsBeanLocal newsBean;

    @EJB
    private SharerBeanLocal sharerBean;

    @EJB
    private ReceiverBeanLocal receiverBean;

    @Inject
    private RoleBean roleBean;

    private List<News> allNews;
    private String searchText;

    @PostConstruct
    public void init() {
        FacesContext facesContext = FacesContext.getCurrentInstance();

        String id = facesContext.getExternalContext()
                .getRequestParameterMap()
                .get("newsId");

        if (id != null) {
            allNews = List.of(newsBean.findById(Integer.valueOf(id)));
        } else {
            allNews = newsBean.getAllNews();
        }
    }

    public List<News> getAllNews() {
        return allNews;
    }

    public void search() {
        if (searchText == null || searchText.trim().isEmpty()) {
            allNews = newsBean.getAllNews();
        } else {
            allNews = receiverBean.searchNews(searchText.trim());
        }
    }

    public void reset() {
        searchText = "";
        allNews = newsBean.getAllNews();
    }

    public void delete(Integer newsId) {
        if (newsId == null) {
            return;
        }
        sharerBean.deleteNews(newsId);
        allNews = newsBean.getAllNews();
    }

    public void toggleLike(Integer newsId) {

        Users u = roleBean.getCurrentUser();
        if (u == null || newsId == null) {
            return;
        }

        receiverBean.toggleLike(u.getUserId(), newsId);
        allNews = newsBean.getAllNews(); // refresh likes
    }

    public boolean isLiked(Integer newsId) {

        Users u = roleBean.getCurrentUser();
        if (u == null || newsId == null) {
            return false;
        }

        return receiverBean.getUserLikeCountOnNews(
                u.getUserId(), newsId) > 0;
    }

    public String goEdit(Integer newsId) {
        if (newsId == null) {
            return null;
        }
        return "/pages/edit_news.xhtml?faces-redirect=true&id=" + newsId;
    }

    public void report(Integer newsId) {

        Users u = roleBean.getCurrentUser();
        if (u == null || newsId == null) {
            return;
        }

        receiverBean.reportNews(u.getUserId(), newsId);
    }

    public String getSearchText() {
        return searchText;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }

    public boolean isReported(Integer newsId) {
        Users u = roleBean.getCurrentUser();
        if (u == null || newsId == null) {
            return false;
        }
        return receiverBean.hasUserReported(u.getUserId(), newsId);
    }

}
