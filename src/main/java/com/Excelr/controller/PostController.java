package com.Excelr.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.Excelr.Service.CommentService;
import com.Excelr.Service.PostService;
import com.Excelr.entity.Comment;
import com.Excelr.entity.Post;
import com.Excelr.entity.User;

import jakarta.servlet.http.HttpSession;

@Controller
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private HttpSession session;

    // Home page showing all posts
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("posts", postService.getAllPosts());
        return "index";
    }

    // User dashboard showing only their posts
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            model.addAttribute("posts", postService.getPostsByUserId(user.getId()));
            return "dashboard";
        }
        return "redirect:/login";
    }

    // Show form to create new post
    @GetMapping("/create")
    public String createPostPage(Model model) {
        model.addAttribute("post", new Post());
        return "create_post";
    }

    // Handle post creation
    @PostMapping("/create")
    public String createPost(@Validated @ModelAttribute Post post, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "create_post";
        }

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        post.setUser(user);
        postService.createPost(post);
        return "redirect:/dashboard";
    }

    // View single post and its comments
    @GetMapping("/view/{id}")
    public String viewPost(@PathVariable Integer id, Model model) {
        Post post = postService.getPostById(id);
        if (post == null) return "redirect:/";

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        List<Comment> comments = commentService.getCommentsByPostId(id);
        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("user", user);
        model.addAttribute("commentObj", new Comment());

        return "view_post";
    }

    // Add comment to a post
    @PostMapping("/comment/{postId}")
    public String addComment(@PathVariable Integer postId, @ModelAttribute Comment comment) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) return "redirect:/login";

        Post post = postService.getPostById(postId);
        if (post == null) return "redirect:/";

        if (currentUser.getId().equals(post.getUser().getId())) {
            return "redirect:/view/" + postId + "?error=cannot_comment_on_own_post";
        }

        comment.setPost(post);
        comment.setUser(currentUser);
        commentService.addComment(comment);
        return "redirect:/view/" + postId;
    }

    // Search posts
    @GetMapping("/search")
    public String searchPosts(@RequestParam("query") String query, Model model) {
        List<Post> posts = postService.searchPosts(query);
        model.addAttribute("posts", posts);
        model.addAttribute("query", query);
        return "index";
    }

    // Show edit form
    @GetMapping("/edit/{id}")
    public String editPost(@PathVariable Integer id, Model model) {
        Post post = postService.getPostById(id);
        User user = (User) session.getAttribute("user");

        if (user == null || post == null || !post.getUser().getId().equals(user.getId())) {
            return "redirect:/dashboard";
        }

        model.addAttribute("post", post);
        return "edit_post";
    }

    // Handle post update
    @PostMapping("/edit/{id}")
    public String updatePost(@PathVariable Integer id, @ModelAttribute Post post) {
        Post existingPost = postService.getPostById(id);
        User user = (User) session.getAttribute("user");

        if (user == null || existingPost == null || !existingPost.getUser().getId().equals(user.getId())) {
            return "redirect:/dashboard";
        }

        existingPost.setTitle(post.getTitle());
        existingPost.setDescription(post.getDescription());
        existingPost.setContent(post.getContent());

        postService.createPost(existingPost);
        return "redirect:/dashboard";
    }

    // Delete post
    @GetMapping("/delete/{id}")
    public String deletePost(@PathVariable Integer id) {
        User user = (User) session.getAttribute("user");
        Post post = postService.getPostById(id);

        if (user != null && post != null && post.getUser().getId().equals(user.getId())) {
            postService.deletePost(id);
        }

        return "redirect:/dashboard";
    }
}
