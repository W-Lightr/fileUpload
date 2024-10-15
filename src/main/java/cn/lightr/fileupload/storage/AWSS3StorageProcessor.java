package cn.lightr.fileupload.storage;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.IdUtil;
import cn.lightr.fileupload.config.AWSS3Config;
import cn.lightr.fileupload.config.LocalStorageConfig;
import cn.lightr.fileupload.utils.AWSS3Util;
import cn.lightr.fileupload.utils.MinioUtil;
import cn.lightr.fileupload.utils.UFileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Lightr
 * @date 2024/10/8
 * @Description 描述
 */
@Slf4j
@Component
public class AWSS3StorageProcessor implements StorageProcessor {

    @Autowired
    private AWSS3Util awss3Util;

    @Resource
    private AWSS3Config awss3Config;

    @Resource
    @Qualifier(value = "localStorageConfig")
    private LocalStorageConfig localStorageConfig;

    @Override
    public String store(InputStream inputStream, Long totalSize, String suffix) throws IOException {
        // String upload = awss3Util.upload(awss3Config.getBucketName(),inputStream,)
        return "";
    }

    @Override
    public String storeWithChunk(InputStream inputStream, String identifier, Integer totalChunks, Integer chunkNumber, Long totalSize, Long chunkSize, String suffix) throws IOException {
        // 构造分片上传路径
        String chunkFilePath = new StringBuffer(localStorageConfig.getChunksPath())
                .append(File.separator)
                .append(identifier)
                .append(File.separator)
                .append(UUID.randomUUID(true).toString()+UFileUtil.SEPARATOR+chunkNumber).toString();
        log.debug("【storeWithChunk】:当前分片文件路径:{}",chunkFilePath);
        //将流写入文件
        UFileUtil.writeStreamToFile(inputStream, new File(chunkFilePath), chunkSize);
        return chunkFilePath;
    }

    @Override
    public void read2OutputStream(String filePath, OutputStream outputStream) throws IOException {

    }

    @Override
    public void delete(String cacheKey, String filePath) throws IOException {
        if (filePath == null){
            throw new RuntimeException("filePath is null");
        }
        awss3Util.delete(awss3Config.getBucketName(), filePath);

    }

    /**
     *
     * @param cacheKey   缓存key 这里直接使用filename截取文件后缀
     * @param attachment 附加信息
     * @return
     * @throws IOException
     */
    @Override
    public String mergeChunks(String cacheKey, Object attachment,String identifier) throws IOException {
        List<String> chunkFilePaths = (List<String>) attachment;
        // 这里cacheKey == filename
        // 构造文件存储路径
        String filePath = UFileUtil.generateFilePath(localStorageConfig.getRootFilePath(), UFileUtil.getFileSuffix(cacheKey));
        //创建文件
        FileUtil.touch(filePath);
        // 遍历分片文件进行排序
        List<File> chunkFiles = chunkFilePaths.stream()
                .map(chunkFilePath -> new File(chunkFilePath))
                .sorted((chunkFile1, chunkFile2) -> {
                    String chunkFile1Name = chunkFile1.getName();
                    String chunkFile2Name = chunkFile2.getName();
                    return UFileUtil.resolveChunkFileNumber(chunkFile1Name).compareTo(UFileUtil.resolveChunkFileNumber(chunkFile2Name));
                })
                .collect(Collectors.toList());
        // 合并文件同时删除合并后的分块文件
        for (File chunkFile : chunkFiles) {
            UFileUtil.appendWrite(Paths.get(filePath), chunkFile.toPath());
            UFileUtil.delete(chunkFile.getAbsolutePath());
        }
        //将合并完成文件分片上传对象存储
        File file = new File(filePath);
        String dxccid = IdUtil.simpleUUID();
        awss3Util.uploadWithChunk(awss3Config.getBucketName(), dxccid,file);
        //删除原文件
        UFileUtil.delete(filePath);
        return dxccid;
    }

    @Override
    public InputStream download(String identifier, String realPath) throws IOException {
        if (realPath == null){
            throw new RuntimeException("realPath is null");
        }
        return awss3Util.getObject(awss3Config.getBucketName(), realPath);
    }
}
