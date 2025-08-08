package com.asia.forum.boardgames.services.impl;

import com.asia.forum.boardgames.dao.IPostDAO2;
import com.asia.forum.boardgames.dao.ITopicDAO2;
import com.asia.forum.boardgames.model.Post;
import com.asia.forum.boardgames.model.Topic;
import com.asia.forum.boardgames.model.User;
import com.asia.forum.boardgames.model.view.ViewPost;
import com.asia.forum.boardgames.model.view.ViewTopic;
import com.asia.forum.boardgames.services.IContentService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ContentService implements IContentService {
    private final ITopicDAO2 topicDAO;
    private final IPostDAO2 postDAO;
    @Autowired
    private HttpSession session;

    @Override
    public List<ViewTopic> showSortedTopicsByLastPost() {
        List<Topic> topics = this.topicDAO.getAll();

        // Sort topics by the date of the latest post in each topic
        topics.sort((topic1, topic2) -> {
            Optional<Post> latestPost1 = this.postDAO.getLatestPostForTopicId(topic1.getId());
            Optional<Post> latestPost2 = this.postDAO.getLatestPostForTopicId(topic2.getId());

            LocalDateTime date1 = latestPost1.map(Post::getDate).orElse(topic1.getDate());
            LocalDateTime date2 = latestPost2.map(Post::getDate).orElse(topic2.getDate());

            return date2.compareTo(date1);
        });

        return convertToViewTopics(topics);
    }

    @Override
    public ViewTopic getTopicById(int id) {
        Optional<Topic> topic = this.topicDAO.getById(id);
        return topic.map(ViewTopic::new).orElse(null);
    }

    @Override
    public List<ViewPost> getAllPostsForTopicId(int topicId) {
        return convertToViewPosts(this.postDAO.getAllPostsForTopicId(topicId));
    }

    @Override
    public Topic createTopic(String title, String author) {
        User user = (User) session.getAttribute("user");
        Topic topic = new Topic();
        topic.setTitle(title);
        topic.setAuthor(user);
        topic.setDate(LocalDateTime.now());
        return this.topicDAO.mergeTopic(topic).orElse(null);
    }

    @Override
    public Post createReply(String content, int topicId, String author) {
        User user = (User) session.getAttribute("user");
        Optional<Topic> topicOpt = this.topicDAO.getById(topicId);

        if (topicOpt.isPresent()) {
            Post post = new Post();
            post.setTopic(topicOpt.get());
            post.setAuthor(user);
            post.setContent(content);
            post.setDate(LocalDateTime.now());
            return this.postDAO.mergePost(post).orElse(null);
        }
        return null;
    }

    @Override
    public HashMap<Integer, List<ViewPost>> getAllPostsForTopics(List<ViewTopic> topics) {
        HashMap<Integer, List<ViewPost>> result = new HashMap<>();
        for (ViewTopic topic : topics) {
            result.put(topic.getId(), convertToViewPosts(this.postDAO.getAllPostsForTopicId(topic.getId())));
        }
        return result;
    }

    @Override
    public List<ViewTopic> searchTopicOrPost(String query) {
        List<Topic> matchedTopics = new ArrayList<>();

        // Search in topic titles
        matchedTopics.addAll(this.topicDAO.findTopicsByTitleContaining(query));

        // Search in post content
        for (Topic topic : this.topicDAO.getAll()) {
            if (!matchedTopics.contains(topic) && this.postDAO.hasPostsContaining(topic.getId(), query)) {
                matchedTopics.add(topic);
            }
        }

        return convertToViewTopics(matchedTopics);
    }

    @Override
    public void updatePost(int topicId, int postId, String newContent) {
        this.postDAO.updatePost(topicId, postId, newContent);
    }

    @Override
    public void deletePost(int topicId, int postId) {
        this.postDAO.deletePost(topicId, postId);
    }

    @Override
    public Post getPost(int topicId, int postId) {
        return this.postDAO.getPost(topicId, postId).orElse(null);
    }

    @Override
    public List<ViewTopic> getTopicsByAuthor(String author) {
        return convertToViewTopics(this.topicDAO.getTopicsByAuthor(author));
    }

    @Override
    public List<ViewPost> getPostsByAuthor(String author) {
        return convertToViewPosts(this.postDAO.getPostsByAuthor(author));
    }

    public List<ViewTopic> convertToViewTopics(List<Topic> topics) {
        List<ViewTopic> viewTopics = new ArrayList<>();
        for (Topic topic : topics) {
            viewTopics.add(new ViewTopic(topic));
        }
        return viewTopics;
    }

    public List<ViewPost> convertToViewPosts(List<Post> posts) {
        List<ViewPost> viewPosts = new ArrayList<>();
        if (posts != null) {
            for (Post post : posts) {
                viewPosts.add(new ViewPost(post));
            }
        }
        return viewPosts;
    }
}
