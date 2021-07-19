package com.sharing.app.rentbox.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 获取签名
 */
public class SignUtils {
    public static String getSign(Map<String, Object> map) {
        if (map == null) {
            return "";
        }

        List<String> list = new ArrayList<>();
        for (Object key : map.keySet()) {
            if (key.equals("sign")) {
                continue;
            }
            String value = map.get(key) == null ? "" : map.get(key).toString();
            list.add(key + "=" + value);
        }
        //KEY升序
        Collections.sort(list);
        String str = StringUtils.join(list, "|");
        String sign = MD5Util.getStringMD5(str);
        return sign;
    }
}
