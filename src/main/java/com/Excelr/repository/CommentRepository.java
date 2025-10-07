package com.Excelr.repository;


	import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Excelr.entity.Comment;
import com.Excelr.entity.Post;

	public interface CommentRepository extends JpaRepository<Comment, Integer>{
		
		public List<Comment> findByPost(Post post);
		
		List<Comment> findCommentsByPostId(Integer postId);

	}

