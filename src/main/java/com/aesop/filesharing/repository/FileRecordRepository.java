package com.aesop.filesharing.repository;

import com.aesop.filesharing.model.FileRecord;
import com.aesop.filesharing.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;


public interface FileRecordRepository extends JpaRepository <FileRecord, Long>{

    List<FileRecord> findByUser (User user);
    List<FileRecord> findByExpiresAtBefore(LocalDateTime dateTime);


}
