package com.ndongoel.testsecurity.controller;

import java.util.Set;

public record Register(String username, String password, Set<String> authorities){}
