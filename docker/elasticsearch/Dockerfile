FROM elasticsearch:8.15.3

# EsProduct 使用 analyzer = smartcn，官方镜像需安装该插件
RUN bin/elasticsearch-plugin install --batch analysis-smartcn
