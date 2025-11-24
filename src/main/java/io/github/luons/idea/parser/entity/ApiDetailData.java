package io.github.luons.idea.parser.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiDetailData {

    private String baseUrl;

    private String comment;

    private String methodName;

    private String url;

    private boolean requestBody;

    private String httpMethod;

    private String returnType;

    private List<ParamInfo> params;

    private EntityField returnInfo;

}
