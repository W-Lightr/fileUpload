package cn.lightr.fileupload.controller;

import cn.lightr.fileupload.config.AWSS3Config;
import cn.lightr.fileupload.utils.AWSS3Util;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 文件分片信息表 前端控制器
 * </p>
 *
 * @author Lightr
 * @since 2024-04-22
 */
@RestController
@RequestMapping("/s3")
public class AWSS3Controller {
    @Resource
    private AWSS3Util awss3Util;

    @Resource
    private AWSS3Config awss3Config;
    @RequestMapping("/getBucketList")
    public List<String> getBucketList(){
        return awss3Util.getBucketList();
    }

    @RequestMapping("/createBucket")
    public boolean createBucket(String bucketName) {
        return awss3Util.createBucket(bucketName);
    }
    @RequestMapping("/delete")
    public boolean delete(String bucketName, String dxccid) {
        if (bucketName==null){
            bucketName = awss3Config.getBucketName();
        }
        return awss3Util.delete(bucketName,dxccid);
    }
    @RequestMapping("/objects")
    public List<S3ObjectSummary> objects(String bucketName) {
        if (bucketName==null){
            bucketName = awss3Config.getBucketName();
        }
        return awss3Util.getBucketAllFileList(bucketName);
    }


}
