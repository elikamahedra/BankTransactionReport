package com.em.service;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.multipart.MultipartFile;

public interface TransactionService {

    String uploadExcel(MultipartFile file);

    ByteArrayResource downloadExcel();
}