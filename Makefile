SRC  = $(wildcard *.java)
BIN  = bin
MAIN = Main

all: compile

compile:
	mkdir -p $(BIN)
	javac -d $(BIN) $(SRC)

run: compile
	java -cp $(BIN) $(MAIN)

clean:
	rm -rf $(BIN)
