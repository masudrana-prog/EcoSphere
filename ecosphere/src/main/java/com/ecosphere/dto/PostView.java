package com.ecosphere.dto;
import com.ecosphere.entity.*; import java.util.List;

/** Everything one feed card needs. */
public record PostView(Post post,long likes,boolean liked,long shares,List<PostComment> comments){}
