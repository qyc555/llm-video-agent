package com.example.server.infrastructure.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 对象存储端口：业务层只关心“上传/读取/删除素材”，不绑定 MinIO SDK。
 *
 * <p>当前由 {@link MinioUtils} 实现；切换 S3、OSS 或本地文件系统时新增实现即可。
 */
public interface ObjectStorage {

    String uploadFile(MultipartFile file) throws Exception;

    String uploadLocalFile(File file) throws Exception;

    String uploadLocalFile(File file, String originalFilename) throws Exception;

    String uploadLocalFile(File file, String originalFilename, String objectPrefix) throws Exception;

    String uploadObject(String objectName, InputStream inputStream, long size, String contentType) throws Exception;

    void copyObjectTo(String objectName, OutputStream outputStream);

    void removeFile(String fileUrl);

    void removeObject(String objectName);

    boolean isManagedFile(String fileUrl);

    boolean isManagedFile(String fileUrl, String objectPrefix);

    String readableSource(String source);

    String objectUrl(String objectName);
}
