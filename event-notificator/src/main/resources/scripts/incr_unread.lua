local key = KEYS[1]
local delta = tonumber(ARGV[1])

if redis.call('EXISTS', key) == 0 then
    return -1  -- Ключа нет, нужно COUNT + SET
end

return redis.call('INCRBY', key, delta)