# 基础镜像
FROM amazoncorretto:11

# 安装 GNU time 工具
# Amazon Linux 2 使用 yum 包管理器
RUN yum -y update && \
    yum install -y time && \
    yum clean all

# 设置工作目录
WORKDIR /app