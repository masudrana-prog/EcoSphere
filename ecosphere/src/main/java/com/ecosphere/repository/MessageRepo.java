package com.ecosphere.repository;
import com.ecosphere.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;

public interface MessageRepo extends JpaRepository<Message,Long>{
    List<Message> findBySenderOrRecipientOrderByCreatedAtDesc(AppUser sender,AppUser recipient);
}