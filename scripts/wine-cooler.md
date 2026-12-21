
```shell
curl http://localhost:8080/api/v1/gpio/status
```

```shell
curl http://localhost:8080/api/v1/chambers
```


### Turn on wine cooler
```shell
curl -X PUT http://localhost:8080/api/v1/winecooler/on
```

### Turn off wine cooler 
```shell
curl -X PUT http://localhost:8080/api/v1/winecooler/off
```