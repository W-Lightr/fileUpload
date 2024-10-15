package cn.lightr.fileupload.utils;

import com.alibaba.fastjson.JSON;
import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import io.minio.*;
import io.minio.messages.Bucket;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.*;
import java.text.DecimalFormat;
import java.util.*;

/**
 * @author Lightr
 * @date 2024/10/6
 * @Description AWSS3Util
 */
@Slf4j
@Component
public class AWSS3Util {
    @Resource
    private AmazonS3 amazonS3;

    public PutObjectResult upload(String bucketName, InputStream fileInputStream, String dxccid) {
        PutObjectResult putResult = null;
        try {
            PutObjectRequest putRequest = new PutObjectRequest(bucketName, dxccid, fileInputStream, null);
            putResult = amazonS3.putObject(putRequest);
           return putResult;
        } catch (Exception e) {
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        } finally {
            if (fileInputStream != null) {
                try {
                    fileInputStream.close();
                } catch (IOException e) {
                    log.error("关闭文件流异常：{}", e.getMessage());
                }
            }
        }
    }
    //分片上传
    public String uploadWithChunk(String bucketName, String key,File file) {
        try {
            InitiateMultipartUploadRequest initRequest = new InitiateMultipartUploadRequest(bucketName, key);
            InitiateMultipartUploadResult initResult = null;
            initResult = amazonS3.initiateMultipartUpload(initRequest);
            long fileLength = file.length();
            long partSize = 5 * 1024 * 1024;//5M
            long filePosition = 0;

            List<PartETag> partETags = new ArrayList<PartETag>();
            UploadPartRequest upRequest = new UploadPartRequest();
            upRequest.setBucketName(bucketName);
            upRequest.setKey(key);
            upRequest.setFile(file);
            upRequest.setUploadId(initResult.getUploadId());
            //上传文件
            for(int i = 1; filePosition < fileLength; i++){
                partSize = Math.min(partSize, (fileLength - filePosition));
                upRequest.setPartNumber(i);
                upRequest.setFileOffset(filePosition);
                upRequest.setPartSize(partSize);
                try {
                    UploadPartResult uploadResult = amazonS3.uploadPart(upRequest);
                    partETags.add(uploadResult.getPartETag());
                }catch(AmazonServiceException ase) {
                    throw new RuntimeException("分片上传失败：" + ase.getMessage());
                }
                filePosition += partSize;
            }
            //上传完成
            CompleteMultipartUploadRequest compRequest = new CompleteMultipartUploadRequest(bucketName, key,
                    initResult.getUploadId(), partETags);
            amazonS3.completeMultipartUpload(compRequest);
            return key;
        } catch (Exception e) {
            throw new RuntimeException("分片上传失败：" +e.getMessage());
        }
    }

    /**
     * 终止分片上传
     * @param bucketName
     * @param key
     * @param uploadId
     */
    public void abortMultiUload(String bucketName, String key, String uploadId){
        AbortMultipartUploadRequest abortUpload = new AbortMultipartUploadRequest(bucketName, key, uploadId);
        try {
            amazonS3.abortMultipartUpload(abortUpload);
        }catch(AmazonServiceException ase){
            throw new RuntimeException("终止分片上传失败：" + ase.getMessage());
        }
    }

    /**
     * description: 文件删除
     */
    public boolean delete(String bucketName, String fileName) {
        try {
            amazonS3.deleteObject(bucketName, fileName);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("AWSS3文件删除失败" + e.getMessage());
        }
    }

    /**
     * description: 删除桶
     *
     * @param bucketName 桶名称
     */
    public boolean removeBucket(String bucketName) {
        try {
            amazonS3.deleteBucket(bucketName);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("AWSS3删除桶失败:" + e.getMessage());
        }
    }

    /**
     * description: 获取桶下所有文件大小
     *
     * @param bucketName 桶名称
     */
    public String getFolderListSize(String bucketName) throws Exception {
        ListObjectsV2Result listObjectsV2Result = amazonS3.listObjectsV2(bucketName);
        long fileSize = 0;
        for (S3ObjectSummary objectSummary : listObjectsV2Result.getObjectSummaries()) {
            fileSize = fileSize+objectSummary.getSize();
        }
        return formatFileSize(fileSize);
    }

    /**
     * description: 格式化文件大小
     *
     * @param fileS 文件的字节长度
     */
    private String formatFileSize(long fileS) {
        DecimalFormat df = new DecimalFormat("#.00");
        String fileSizeString = "";
        String wrongSize = "0B";
        if (fileS == 0) {
            return wrongSize;
        }
        if (fileS < 1024) {
            fileSizeString = df.format((double) fileS) + " B";
        } else if (fileS < 1048576) {
            fileSizeString = df.format((double) fileS / 1024) + " KB";
        } else if (fileS < 1073741824) {
            fileSizeString = df.format((double) fileS / 1048576) + " MB";
        } else {
            fileSizeString = df.format((double) fileS / 1073741824) + " GB";
        }
        return fileSizeString;
    }


    /**
     * description: 获取桶列表
     */
    public List<String> getBucketList() {
        List<com.amazonaws.services.s3.model.Bucket> buckets = null;
        try {
            buckets = amazonS3.listBuckets();
        } catch (Exception e) {
            throw new RuntimeException("AWS S3获取桶列表失败：" + e.getMessage());
        }
        List<String> list = new ArrayList<>();
        for (com.amazonaws.services.s3.model.Bucket bucket : buckets) {
            String name = bucket.getName();
            list.add(name);
        }
        return list;
    }
    public List<S3ObjectSummary> getBucketAllFileList(String bucketName) {
        List<com.amazonaws.services.s3.model.Bucket> buckets = null;
        try {
            ObjectListing objectListing = amazonS3.listObjects(bucketName);
            return objectListing.getObjectSummaries();
        } catch (Exception e) {
            throw new RuntimeException("AWS S3获取桶列表失败：" + e.getMessage());
        }
    }

    /**
     * description: 创建桶
     */
    public boolean createBucket(String bucketName) {
        try {
            boolean b = amazonS3.doesBucketExistV2(bucketName);
            if (!b) {
                amazonS3.createBucket(bucketName);
            }
            return true;
        } catch (Exception e) {
            throw new RuntimeException("AWS S3创建桶失败：" + e.getMessage());
        }
    }

    /**
     * description: 判断桶是否存在
     */
    public boolean bucketExists(String bucketName) {
        try {
            return amazonS3.doesBucketExistV2(bucketName);
        } catch (Exception e) {
            throw new RuntimeException("AWSS3判断桶是否存在出错：" + e.getMessage());
        }
    }
    // 获取文件对象下载
    public InputStream getObject(String bucketName,String key) {
        try {
            S3Object s3Object = amazonS3.getObject(bucketName, key);
            return s3Object.getObjectContent().getDelegateStream();
        } catch (Exception e) {
            throw new RuntimeException("获取文件对象出错：" + e.getMessage());
        }
    }
}
