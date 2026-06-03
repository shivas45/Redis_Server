import socket

def send(cmd):
    s = socket.socket()
    s.connect(("localhost", 6379))
    s.send(cmd.encode())
    data = s.recv(1024).decode()
    s.close()
    return data

print("PING ->", send("*1\r\n$4\r\nPING\r\n"))

send("*3\r\n$3\r\nSET\r\n$4\r\nname\r\n$6\r\nShivam\r\n")

print("GET ->", send("*2\r\n$3\r\nGET\r\n$4\r\nname\r\n"))
